#!/usr/bin/env python3
"""Manually release a leaked audit/deslop lock after an agent was killed.

When you interrupt (kill) a deslop-fixer / test-coverage-auditor /
security-auditor agent, its SubagentStop release never fires, so its in-flight
record (audit-inflight.json) and its mutex entry (audit-running.json) leak. The
Stop hook then keeps reporting "already in flight" and audit-gate denies new
launches until the record ages out past audit_lock.TTL_SECONDS. Run this to
release both immediately.

It does NOT stamp any file as audited: a killed run did no work, so its files
must stay pending and the next Stop re-requests the run.

Usage:
    unlock-audit.py                              release ALL agents
    unlock-audit.py deslop-fixer                 release one agent
    unlock-audit.py deslop-fixer security-auditor
"""
import sys
import time

import audit_lock
import audit_stamp


def _fmt_age(seconds):
	minutes = seconds // 60
	return f"{minutes}m" if minutes else f"{seconds}s"


def main(argv):
	agents = argv[1:] or sorted(audit_stamp.KNOWN_AGENTS)
	unknown = [a for a in agents if a not in audit_stamp.KNOWN_AGENTS]
	if unknown:
		sys.stderr.write("unlock-audit: unknown agent(s): " + ", ".join(unknown) + "\n")
		sys.stderr.write("known agents: " + ", ".join(sorted(audit_stamp.KNOWN_AGENTS)) + "\n")
		return 2

	now = int(time.time())
	ttl_minutes = audit_lock.TTL_SECONDS // 60
	released = []
	for agent in agents:
		recorded_at = audit_stamp.inflight_recorded_at(agent)
		had_record = recorded_at is not None or agent in audit_lock.blocking_agents(agent)
		audit_stamp.clear_inflight(agent)
		audit_lock.release(agent)
		if had_record:
			age = f" (locked {_fmt_age(now - recorded_at)} ago; auto-heals at {ttl_minutes}m)" if recorded_at else ""
			released.append(agent + age)

	if released:
		print("unlock-audit: released (no stamps written): " + ", ".join(released))
	else:
		print("unlock-audit: nothing was in flight for " + ", ".join(agents))
	print("Affected files stay PENDING; the next Stop re-requests the audit/deslop.")
	return 0


if __name__ == "__main__":
	sys.exit(main(sys.argv))
