#!/usr/bin/env python3
"""Shared audit-stamping + in-flight state for the audit/deslop agent hooks.

Why this module exists: an `Agent` tool call is ASYNC. The tool result
("Async agent launched successfully") comes back at DISPATCH, so the PostToolUse
hook fires while the subagent is still running, minutes before it truly
finishes. Releasing the lock or stamping files from PostToolUse therefore
happens at the wrong time: the mutex is freed early (audits overlap deslop) and
deslop's stamp captures the PRE-edit hash (files re-flag as pending after the
real edit lands).

The fix splits the lifecycle across the two events that fire at the RIGHT times:

    audit-gate.py    PreToolUse(Agent)  at dispatch:   acquire lock + record_inflight
    subagent-stop.py SubagentStop       at completion: release lock + stamp_completion

SubagentStop fires at the subagent's true completion, but its stdin carries only
`agent_type`/`agent_id`, NOT the original prompt. So audit-gate records the
file paths and their dispatch-time hashes at dispatch into
audit-inflight.json, keyed by agent. The mutex guarantees at most one instance
of each agent runs at once, so `agent` is a safe correlation key. subagent-stop
consumes that record at completion.

All state files live under .claude/state. Paths are module-level so tests can
redirect them to a temp dir.
"""
import datetime
import hashlib
import importlib.util
import json
import os
import re
import sys
import time

import audit_lock
from audit_lock import COVERAGE_AGENT, DESLOP_AGENT, KNOWN_AGENTS, SECURITY_AGENT

_HOOK_DIR = os.path.dirname(os.path.abspath(__file__))
# CLAUDE_AUDIT_STATE_DIR lets tests redirect subprocess hooks off the real
# .claude/state; unset in production.
_STATE_DIR = os.environ.get("CLAUDE_AUDIT_STATE_DIR") or os.path.join(_HOOK_DIR, "..", "state")
_STAMPS_FILE = os.path.join(_STATE_DIR, "audit-stamps.json")
_PERMISSIONS_FILE = os.path.join(_STATE_DIR, "audit-permissions.json")
_INFLIGHT_FILE = os.path.join(_STATE_DIR, "audit-inflight.json")
_STAMPS_VERSION = 1
_INFLIGHT_VERSION = 1

# Agents whose stamps follow a file across a deslop-fixer edit, IF the file's
# pre-deslop hash matched the existing stamp.
PROMOTABLE_AGENTS = (COVERAGE_AGENT, SECURITY_AGENT)

# Match Java paths in agent prompts. Agents are invoked with explicit absolute
# paths via the slash commands; relative src/... paths are a fallback.
_ABS_PATH_RE = re.compile(r"(/[A-Za-z0-9_\-./]+\.java)\b")
_REL_PATH_RE = re.compile(r"\b(src/[A-Za-z0-9_\-./]+\.java)\b")


def _now():
	return int(time.time())


def hash_file(path):
	try:
		with open(path, "rb") as f:
			return hashlib.sha256(f.read()).hexdigest()
	except (FileNotFoundError, OSError):
		return None


def extract_paths(prompt):
	"""Return canonicalized absolute paths of the Java files named in `prompt`
	that exist on disk."""
	if not isinstance(prompt, str):
		return []
	candidates = set()
	candidates.update(_ABS_PATH_RE.findall(prompt))
	candidates.update(_REL_PATH_RE.findall(prompt))
	results = []
	for p in candidates:
		canonical = os.path.realpath(p)
		if os.path.isfile(canonical):
			results.append(canonical)
	return results


def _write_json(path, data):
	os.makedirs(_STATE_DIR, exist_ok=True)
	tmp = f"{path}.{os.getpid()}.tmp"
	with open(tmp, "w", encoding="utf-8") as f:
		json.dump(data, f, indent=2, sort_keys=True)
	os.replace(tmp, path)


# --- in-flight (paths recorded at dispatch, consumed at completion) ---------

def _read_inflight_all():
	try:
		with open(_INFLIGHT_FILE, encoding="utf-8") as f:
			data = json.load(f)
		if not isinstance(data, dict) or data.get("version") != _INFLIGHT_VERSION:
			return {}
		inflight = data.get("inflight")
		return inflight if isinstance(inflight, dict) else {}
	except (FileNotFoundError, OSError, json.JSONDecodeError):
		return {}


def record_inflight(agent, session, paths):
	"""Record, at dispatch, the files `agent` will operate on, each with its
	dispatch-time hash. deslop-fixer uses it to promote matching coverage/security
	stamps; a read-only auditor uses it to stamp only a file nobody edited while
	it ran.

	Overwrites any prior record for the same agent (a stale dispatch that never
	completed must not pin the wrong paths). Best-effort: a write failure just
	means completion has nothing to stamp, which the Stop hook re-flags."""
	if agent not in KNOWN_AGENTS:
		return
	try:
		path_hashes = {p: hash_file(p) for p in paths}
		with audit_lock._FileLock():
			inflight = _read_inflight_all()
			inflight[agent] = {
				"session": session,
				"recorded_at": _now(),
				"paths": path_hashes,
			}
			_write_json(_INFLIGHT_FILE, {"version": _INFLIGHT_VERSION, "inflight": inflight})
	except (OSError, ValueError) as e:
		sys.stderr.write(f"audit_stamp: failed to record in-flight for {agent}: {e}\n")


def read_inflight(agent):
	"""Return (path_hashes, session) recorded at dispatch for `agent`, where
	path_hashes maps canonical path -> dispatch-time hash (null for a file that
	was missing then). Empty dict / None if nothing was recorded."""
	entry = _read_inflight_all().get(agent)
	if not isinstance(entry, dict):
		return {}, None
	paths = entry.get("paths")
	if not isinstance(paths, dict):
		paths = {}
	return paths, entry.get("session")


def inflight_recorded_at(agent):
	"""The dispatch timestamp recorded for `agent`'s in-flight run, or None if
	there is no record. Lets callers (e.g. unlock-audit.py) report a lock's age
	against audit_lock.TTL_SECONDS rather than duplicating a threshold."""
	entry = _read_inflight_all().get(agent)
	if isinstance(entry, dict) and isinstance(entry.get("recorded_at"), (int, float)):
		return int(entry["recorded_at"])
	return None


def _drop_inflight(agent):
	"""clear_inflight without taking the lock, for callers that already hold it."""
	inflight = _read_inflight_all()
	if agent not in inflight:
		return
	del inflight[agent]
	_write_json(_INFLIGHT_FILE, {"version": _INFLIGHT_VERSION, "inflight": inflight})


def clear_inflight(agent):
	try:
		with audit_lock._FileLock():
			_drop_inflight(agent)
	except (OSError, ValueError):
		pass


def unchanged_inflight(agent, paths):
	"""True if `agent` has an in-flight run whose recorded paths cover every path
	in `paths` and none has been modified since that run's dispatch
	(mtime <= recorded_at). Lets a caller tell the model an identical run already
	covers the current file state, so re-running would be redundant.

	False on empty `paths`, an unknown agent, a missing/partial record, a record
	older than audit_lock.TTL_SECONDS (a leaked dispatch from a killed agent, the
	same staleness bound the mutex uses), or any stat error. Any doubt errs
	toward 'not covered' (toward re-running)."""
	if agent not in KNOWN_AGENTS or not paths:
		return False
	entry = _read_inflight_all().get(agent)
	if not isinstance(entry, dict):
		return False
	recorded_at = entry.get("recorded_at")
	inflight_paths = entry.get("paths")
	if not isinstance(recorded_at, (int, float)) or not isinstance(inflight_paths, dict):
		return False
	if _now() - recorded_at >= audit_lock.TTL_SECONDS:
		return False
	for p in paths:
		canonical = os.path.realpath(p)
		if canonical not in inflight_paths:
			return False
		try:
			if os.path.getmtime(canonical) > recorded_at:
				return False
		except OSError:
			return False
	return True


# --- stamps ----------------------------------------------------------------

def read_stamps():
	try:
		with open(_STAMPS_FILE, encoding="utf-8") as f:
			data = json.load(f)
		if not isinstance(data, dict) or data.get("version") != _STAMPS_VERSION:
			return {"version": _STAMPS_VERSION, "files": {}}
		if not isinstance(data.get("files"), dict):
			data["files"] = {}
		return data
	except (FileNotFoundError, OSError, json.JSONDecodeError):
		return {"version": _STAMPS_VERSION, "files": {}}


def write_stamps(data):
	try:
		_write_json(_STAMPS_FILE, data)
	except OSError as e:
		sys.stderr.write(f"audit_stamp: failed to write stamps: {e}\n")


def consume_permission(agent):
	"""Remove the permission entry for the agent that just finished. One grant =
	one run; re-running needs a fresh grant from audit-reminder or allow-audit."""
	try:
		with open(_PERMISSIONS_FILE, encoding="utf-8") as f:
			data = json.load(f)
		if not isinstance(data, dict):
			return
		perms = data.get("permissions") if isinstance(data.get("permissions"), dict) else {}
		if agent not in perms:
			return
		del perms[agent]
		data["permissions"] = perms
		_write_json(_PERMISSIONS_FILE, data)
	except (FileNotFoundError, OSError, json.JSONDecodeError):
		pass


def _load_reminder():
	"""audit-reminder.py isn't importable by name (the dash), so load it by path."""
	path = os.path.join(_HOOK_DIR, "audit-reminder.py")
	spec = importlib.util.spec_from_file_location("audit_reminder_for_stamp", path)
	module = importlib.util.module_from_spec(spec)
	spec.loader.exec_module(module)
	return module


def _event_time(event):
	"""The event's `timestamp` as epoch seconds, or None when absent or unparseable."""
	stamp = event.get("timestamp")
	if not isinstance(stamp, str):
		return None
	try:
		return datetime.datetime.fromisoformat(stamp.replace("Z", "+00:00")).timestamp()
	except ValueError:
		return None


def main_session_edits_since(transcript_path, since, paths):
	"""The subset of `paths` the main session wrote at or after `since` (epoch
	seconds), read from the `assistant` events of its transcript. Subagent events
	(`isSidechain`) don't count, so deslop's own edits never hold a file back. An
	assistant event with no usable timestamp counts as recent. Returns every path when the transcript is
	missing or unreadable, since an edit then can't be ruled out."""
	paths = set(paths)
	if not isinstance(transcript_path, str) or not transcript_path:
		return paths
	canonical = {os.path.realpath(p): p for p in paths}
	try:
		reminder = _load_reminder()
		held = set()
		with open(transcript_path, encoding="utf-8") as f:
			for raw in f:
				try:
					event = json.loads(raw)
				except json.JSONDecodeError:
					continue
				# Other event types replay old messages (e.g. `api-request-blob`,
				# with no timestamp), which would read as fresh edits.
				if not isinstance(event, dict) or event.get("type") != "assistant" or event.get("isSidechain"):
					continue
				message = event.get("message")
				if not isinstance(message, dict) or message.get("role") != "assistant":
					continue
				content = message.get("content")
				if not isinstance(content, list):
					continue
				when = _event_time(event)
				if when is not None and when < since:
					continue
				for block in content:
					if not isinstance(block, dict) or block.get("type") != "tool_use":
						continue
					tool_input = block.get("input") or {}
					if block.get("name") == "Bash":
						edited = reminder.bash_edited_paths(tool_input.get("command") if isinstance(tool_input, dict) else None)
					elif block.get("name") in reminder.EDIT_TOOLS:
						edited = [os.path.realpath(p) for p in reminder.extract_edited_paths(tool_input)]
					else:
						continue
					held.update(canonical[p] for p in edited if p in canonical)
		return held
	except (OSError, UnicodeDecodeError, ImportError, SyntaxError):
		return paths


def stamp_completion(agent, transcript_path=None):
	"""Stamp every in-flight file for `agent` at its CURRENT (completion-time)
	hash, then consume the agent's permission and clear its in-flight record.

	For deslop-fixer, any coverage/security stamp whose hash matches the file's
	recorded PRE-deslop hash is promoted to the post-deslop hash first, so files
	that were already audited at the pre-edit state stay audited.

	A read-only auditor stamps a file only when it still hashes to its dispatch
	hash. An edit made while the auditor ran is one it may never have read, so
	that file stays pending.

	deslop-fixer edits its files itself, so the hash can't tell its edits from
	the main session's. Instead, a file the main session wrote after the dispatch,
	per `transcript_path` (the parent session's transcript), gets neither the
	deslop stamp nor a promotion and stays pending. A missing or unreadable
	transcript holds back every file.

	Returns (stamped_count, promoted_count). A no-op returning (0, 0) if nothing
	was in flight (e.g. a leaked/late SubagentStop). A record with no paths still
	consumes the grant, so a prompt naming no file cannot keep one alive."""
	with audit_lock._FileLock():
		if agent not in _read_inflight_all():
			return 0, 0
		path_hashes, _ = read_inflight(agent)
		held = set()
		if agent == DESLOP_AGENT and path_hashes:
			held = main_session_edits_since(transcript_path, inflight_recorded_at(agent) or 0, path_hashes)
		now = _now()
		stamps = read_stamps()
		files = stamps.setdefault("files", {})
		stamped = 0
		promoted = 0
		for path, pre_hash in path_hashes.items():
			current = hash_file(path)
			if current is None:
				continue
			if path in held or (agent != DESLOP_AGENT and current != pre_hash):
				continue
			entry = files.setdefault(path, {})
			if agent == DESLOP_AGENT and pre_hash:
				for promote_agent in PROMOTABLE_AGENTS:
					existing = entry.get(promote_agent)
					if isinstance(existing, dict) and existing.get("hash") == pre_hash:
						existing["hash"] = current
						existing["stamped_at"] = now
						promoted += 1
			entry[agent] = {"hash": current, "stamped_at": now, "source": "agent"}
			stamped += 1
		write_stamps(stamps)
		consume_permission(agent)
		_drop_inflight(agent)
		return stamped, promoted
