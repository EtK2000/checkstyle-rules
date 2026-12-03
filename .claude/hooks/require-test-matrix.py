#!/usr/bin/env python3
"""
PreToolUse hook: blocks Edit/Write on production source files until the
conversation transcript contains evidence that a test matrix was presented.

Production files: src/main/java/**/*.java
Exempt files: test files, docs, configs, build files, resources, hooks, etc.

The hook is bypassed when a /deslop skill invocation is found in the
transcript (comment-only cleanup doesn't need a test matrix).

Otherwise, the hook looks for assistant messages containing test-matrix
markers: at least 3 of these indicators in the same assistant message:
  - "clean" or "clean file" or "clean case"
  - "violation" or "violation file" or "violation case"
  - "boundary" or "boundary pair"
  - "token type" or "AST token"
  - "permutation" or "matrix" or "coverage matrix"
  - "edge case"

A PreToolUse event fired inside a subagent carries `agent_id`, but its
`transcript_path` is still the parent session's transcript, and a subagent can
never end a turn there. So for a subagent the hook also accepts a matrix from an
earlier assistant message in the subagent's OWN transcript. That transcript's
path is derived from `session_id` and `agent_id`, never taken from the payload,
so a payload can't point the hook at an arbitrary file. An assistant message
counts only once it is provably finished: every tool call it made already has a
result later in the transcript (or, with no tool calls, a user event follows
it), and it is not the message holding the tool call being checked.

Only text blocks count, never thinking blocks. A matrix the model composes
while reasoning is stored as a thinking block, and with adaptive thinking that
block holds only a short summary of the reasoning, never the matrix itself.
When such a summary passes the phrase gate in an otherwise eligible message,
the block message says so, so the agent restates the matrix as reply text.

Known gap: when a subagent's matrix message also makes parallel tool calls, a
sibling call's result can reach the transcript before the current call's own
entry. The message then reads as finished and counts for an edit made in that
same message. This is accepted: the hook guards against forgetting the matrix,
not against an adversary.

This is a heuristic, not a guarantee. It catches the obvious case of jumping
straight to code without presenting any test plan.
"""
import json
import os
import sys

# Minimum number of distinct matrix indicators in a single assistant message
_MIN_INDICATORS = 3

_FOUND, _NOT_FOUND, _ONLY_IN_THINKING = "found", "not found", "only in thinking"

_INDICATORS = [
	["clean", "clean file", "clean case"],
	["violation", "violation file", "violation case"],
	["boundary", "boundary pair"],
	["token type", "ast token"],
	["permutation", "matrix", "coverage matrix"],
	["edge case"],
]


def _is_production_source(file_path):
	"""Return True if the file is a production Java source file."""
	if not file_path:
		return False
	normalized = file_path.replace("\\", "/")
	return "src/main/java/" in normalized and normalized.endswith(".java")


def _count_indicators(text):
	"""Count how many distinct indicator groups appear in the text."""
	lower = text.lower()
	count = 0
	for group in _INDICATORS:
		if any(term in lower for term in group):
			count += 1
	return count


def _scan_transcript(transcript_path):
	"""Walk the transcript looking for a matrix OR a deslop skill invocation."""
	if not transcript_path or not os.path.exists(transcript_path):
		return False
	with open(transcript_path, encoding="utf-8") as f:
		for raw in f:
			raw = raw.strip()
			if not raw:
				continue
			try:
				event = json.loads(raw)
			except json.JSONDecodeError:
				continue
			msg = event.get("message")
			if not isinstance(msg, dict):
				continue
			role = msg.get("role")
			content = msg.get("content")
			if role == "assistant":
				if isinstance(content, str):
					if _count_indicators(content) >= _MIN_INDICATORS:
						return True
				elif isinstance(content, list):
					full_text = ""
					for block in content:
						if isinstance(block, dict) and block.get("type") == "text":
							full_text += block.get("text", "") + "\n"
					if _count_indicators(full_text) >= _MIN_INDICATORS:
						return True
			elif role == "user":
				if isinstance(content, str) and "<command-name>/deslop</command-name>" in content:
					return True
				elif isinstance(content, list):
					for block in content:
						if isinstance(block, dict) and block.get("type") == "text":
							if "<command-name>/deslop</command-name>" in block.get("text", ""):
								return True
	return False


def _read_events(path):
	events = []
	with open(path, encoding="utf-8") as f:
		for raw in f:
			raw = raw.strip()
			if not raw:
				continue
			try:
				event = json.loads(raw)
			except json.JSONDecodeError:
				continue
			if isinstance(event, dict):
				events.append(event)
	return events


def _subagent_transcript_path(hook_input):
	"""The subagent's own transcript, or None outside a subagent or when the ids escape its directory."""
	agent_id = hook_input.get("agent_id")
	session_id = hook_input.get("session_id")
	transcript_path = hook_input.get("transcript_path")
	if not all(isinstance(value, str) for value in (agent_id, session_id, transcript_path)):
		return None
	if os.path.basename(transcript_path) != session_id + ".jsonl":
		return None
	subagents_dir = os.path.join(os.path.dirname(transcript_path), session_id, "subagents")
	path = os.path.join(subagents_dir, f"agent-{agent_id}.jsonl")
	if os.path.dirname(os.path.realpath(path)) != os.path.realpath(subagents_dir):
		return None
	return path


def _scan_subagent_transcript(hook_input, path):
	"""
	Classify the finished, earlier assistant messages of the subagent's own transcript at `path`:
	_FOUND when one has a matrix in its text, _ONLY_IN_THINKING when the only matrix is in a thinking
	block, _NOT_FOUND otherwise (including an unreadable transcript).
	"""
	if path is None:
		return _NOT_FOUND
	try:
		events = _read_events(path)
	except (OSError, UnicodeDecodeError):
		return _NOT_FOUND
	current_tool_use_id = hook_input.get("tool_use_id")
	messages = {}
	order = []
	answered = set()
	last_user_index = -1
	for index, event in enumerate(events):
		msg = event.get("message")
		if not isinstance(msg, dict):
			continue
		content = msg.get("content")
		blocks = content if isinstance(content, list) else []
		if event.get("type") == "user" and msg.get("role") == "user":
			last_user_index = index
			for block in blocks:
				if isinstance(block, dict) and block.get("type") == "tool_result":
					answered.add(block.get("tool_use_id"))
		elif event.get("type") == "assistant" and msg.get("role") == "assistant":
			key = msg.get("id") or f"event-{index}"
			if key not in messages:
				messages[key] = {"text": "", "thinking": "", "tool_ids": set(), "last_index": index}
				order.append(key)
			entry = messages[key]
			entry["last_index"] = index
			if isinstance(content, str):
				entry["text"] += content + "\n"
			for block in blocks:
				if not isinstance(block, dict):
					continue
				if block.get("type") == "text":
					entry["text"] += block.get("text", "") + "\n"
				elif block.get("type") == "thinking":
					entry["thinking"] += str(block.get("thinking", "")) + "\n"
				elif block.get("type") == "tool_use":
					entry["tool_ids"].add(block.get("id"))
	result = _NOT_FOUND
	for key in order:
		entry = messages[key]
		if current_tool_use_id in entry["tool_ids"]:
			continue
		if entry["tool_ids"]:
			finished = entry["tool_ids"] <= answered
		else:
			finished = last_user_index > entry["last_index"]
		if not finished:
			continue
		if _count_indicators(entry["text"]) >= _MIN_INDICATORS:
			return _FOUND
		if _count_indicators(entry["thinking"]) >= _MIN_INDICATORS:
			result = _ONLY_IN_THINKING
	return result


def main():
	try:
		hook_input = json.load(sys.stdin)
	except json.JSONDecodeError:
		sys.exit(0)

	tool_input = hook_input.get("tool_input", {})
	file_path = tool_input.get("file_path", "")

	if not _is_production_source(file_path):
		sys.exit(0)

	transcript_path = hook_input.get("transcript_path")
	if _scan_transcript(transcript_path):
		sys.exit(0)
	subagent_path = _subagent_transcript_path(hook_input)
	subagent_result = _scan_subagent_transcript(hook_input, subagent_path)
	if subagent_result == _FOUND:
		sys.exit(0)

	reason = (
		"BLOCKED: You are editing a production source file without presenting a "
		"test matrix first. Per docs/testing.md, the test matrix is the FIRST "
		"deliverable before any implementation code.\n\n"
		"Present the matrix now. It must include:\n"
		"  1. Every AST token type the check/fixer will handle\n"
		"  2. Clean examples (code that should NOT trigger)\n"
		"  3. Violation examples (code that SHOULD trigger)\n"
		"  4. Boundary pairs (nearby clean/violation values)\n"
		"  5. Edge cases (empty, nested, unusual constructs)\n"
		"  6. Fixer return paths (null, SkipResult, FixResult triggers)\n\n"
		"Write actual code snippets, not descriptions. The matrix IS the plan.\n"
		"One message must name at least 3 of: clean, violation, boundary, token\n"
		"type, matrix/permutation, edge case.\n\n"
		"IMPORTANT - the matrix must land in a COMPLETED turn BEFORE the edit:\n"
		"  - This hook reads the transcript FILE, so the message you are writing\n"
		"    right now is not in it yet. Presenting the matrix and calling Edit in\n"
		"    the same turn is blocked again. Present it, end the turn, then edit.\n"
		"  - In a subagent, which can't end a turn, the matrix counts once its\n"
		"    message is finished: put it in a message whose tool calls have all\n"
		"    returned (e.g. a read-only Bash call), then edit from a LATER message.\n"
		"  - Only your own assistant-role reply text counts. A test-matrix-author\n"
		"    subagent report arrives as a tool result, not as your message, so it\n"
		"    does NOT unblock this. Restate the matrix in your own message.\n"
		"  - Your reasoning never counts. A matrix composed while thinking is\n"
		"    stored as a thinking block that keeps only a summary. Start the\n"
		"    message with the matrix as reply text, with no reasoning before it."
	)
	if subagent_result == _ONLY_IN_THINKING:
		reason += (
			"\n\nYour earlier matrix is in a thinking block, not in reply text, so it\n"
			"was never presented. Restate it as reply text."
		)
	if subagent_path is not None:
		reason += (
			f"\n\nThis hook reads {subagent_path}. A matrix that counts is in an\n"
			"assistant event whose content has a \"type\": \"text\" block."
		)
	json.dump({
		"hookSpecificOutput": {
			"hookEventName": "PreToolUse",
			"permissionDecision": "deny",
			"permissionDecisionReason": reason,
		}
	}, sys.stdout)


if __name__ == "__main__":
	main()
