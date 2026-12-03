#!/usr/bin/env python3
"""
PreToolUse hook on Bash: denies `ack-skip.py` unless the user has already
approved the skip.

Approval is the user picking the option labeled exactly "Skip the audit" in an
AskUserQuestion, in THIS session, not yet spent on an ack-skip, and with no
audit-relevant edit after it. That is the same condition audit-reminder.py
applies at stop time, read through its own `skip_approval_on_record` so the two
cannot drift apart.

What counts as a call deliberately does not match: this gate denies any command
that NAMES the script, while the Stop hook credits only one in command position.
Denying a mention costs a retry, crediting one spends the approval.

Without this gate the script still cannot skip anything (the Stop hook ignores
an unapproved invocation), but it runs and prints "acknowledging skip for ALL
pending audits", which reads like success. This moves the answer to the moment
of the call and says what to do instead.

Fail-open by design: a missing or unreadable transcript allows the call. The
gate exists to report the refusal earlier, not to be the enforcement. The Stop
hook is authoritative and rejects an unapproved ack-skip regardless.
"""
import importlib.util
import json
import os
import sys

_HOOK_DIR = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, _HOOK_DIR)


def _load_reminder():
	"""audit-reminder.py isn't importable by name (the dash), so load it by path."""
	path = os.path.join(_HOOK_DIR, "audit-reminder.py")
	spec = importlib.util.spec_from_file_location("audit_reminder_shared", path)
	module = importlib.util.module_from_spec(spec)
	spec.loader.exec_module(module)
	return module


def main():
	try:
		hook_input = json.load(sys.stdin)
	except (json.JSONDecodeError, ValueError):
		sys.exit(0)

	tool_input = hook_input.get("tool_input")
	if not isinstance(tool_input, dict):
		sys.exit(0)

	# Every Bash call runs this hook; skip loading the Stop hook's module for the
	# commands that cannot name the script.
	command = tool_input.get("command")
	if not isinstance(command, str) or "ack-skip.py" not in command:
		sys.exit(0)

	try:
		reminder = _load_reminder()
	except (OSError, ImportError, SyntaxError):
		sys.exit(0)

	if reminder.names_ack_skip(hook_input.get("tool_name"), tool_input) is None:
		sys.exit(0)

	transcript_path = hook_input.get("transcript_path")
	if not transcript_path or not os.path.exists(transcript_path):
		sys.exit(0)
	try:
		if reminder.skip_approval_on_record(transcript_path, hook_input.get("session_id")):
			sys.exit(0)
	except OSError:
		sys.exit(0)

	reason = (
		"BLOCKED: no skip approval on record. Running ack-skip.py is not the "
		"approval. The user picking it is, and the Stop hook would ignore this "
		"invocation.\n\n"
		"Ask first, in this same turn:\n"
		"  1. State the case for skipping: what you edited, why it cannot change "
		"behavior.\n"
		f"  2. Call AskUserQuestion with exactly two options, labeled "
		f"\"{reminder.SKIP_APPROVAL_LABEL}\" and \"Run the audits\". Do not append "
		"\"(Recommended)\" or anything else to the skip label.\n"
		f"  3. Only if \"{reminder.SKIP_APPROVAL_LABEL}\" is picked, run this "
		"script again. If \"Run the audits\" is picked, run them and do not come "
		"back here. If the user typed a reply instead of picking, even one that "
		"plainly means yes, only a picked label is recorded, so re-ask ONCE "
		"saying you need the button; never treat the text as approval, and never "
		"run the audits against what they said.\n\n"
		"An approval already given is void once you edit an audit-relevant file "
		"again: that batch needs its own question."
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
