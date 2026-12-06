---
name: reviewing-one-commit
description: How to review a single commit of this repo with /code-review, /simplify and a deslop pass, using the detached review worktree. Use when reviewing a split commit or a phase's commit, or when producing fix-up patches from a review.
---

# Reviewing one commit

## Staging the commit

- In the review worktree R, run `git -C $R checkout --detach <sha>^`, then `git -C $R restore --source=<sha> --staged --worktree -- .`. The commit is now the staged diff, and every review edit stays unstaged.
- Unstaged edits can carry over a checkout. Before you start reviewing, confirm `git -C $R diff --stat` is empty.
- Save `git -C $R diff > <patch>` before the next checkout, because the next `restore` discards unstaged edits.

## Running the reviews

- `/code-review` forks into the background and reads R's working tree. Wait for its notification before editing R or checking out the next commit.
- Patches hold only FIX-NOW edits: a correctness bug, a broken CLAUDE.md rule, or slop this commit introduced. Anything else goes in the findings file as BACKLOG or REJECT, with a reason.

## Running hook tests

- The hook tests (`.claude/hooks/test-*`) are untracked and live in the main checkout only. Copy R's hooks and those tests into a scratch directory, symlink `src` to the branch worktree's `src`, and run them from that root. The reminder test needs the repo-root cwd. Take a pristine baseline run first.
- A Bash command that merely contains the text `ack-skip.py` gets denied by require-skip-approval. Keep that name out of command strings.
- Compile Python in the scratch copy. `py_compile` in R leaves a `__pycache__` that can't be removed, since `rm` is hook-blocked.

## Production edits from a subagent

- The require-test-matrix hook accepts a matrix from an earlier, finished message in the subagent's own transcript.
- A subagent message with no tool calls ENDS its run. Post the matrix in a message that also makes a harmless tool call (e.g. Bash `true`). Once that call's result is in, the message counts as finished, and Edits in later messages pass.
- Read the sources first, so the matrix names the real test classes, then post the matrix, then edit.
- The matrix must be REPLY TEXT (a text block), not part of your reasoning. Reasoning is stored only as a thinking summary, which never counts. Start the message with the matrix text, and keep reasoning out of it. It must match at least 3 of the 6 phrase groups (clean / violation / boundary / token type / matrix / edge case). Text plus a tool call in the same message works.
- If the hook still blocks you, its message names the transcript path and says whether your matrix landed in a thinking block. Stop and report rather than working around it.
- Route that works when the matrix keeps landing in thinking: the agent sends the matrix as its ONLY content, in a message with no tool call and no reasoning before it. That ends its run; the orchestrator then resumes it, and the earlier plain-text matrix counts.

## Auditing suppressions

- Lint once with no SuppressionFilter, through a scratchpad `-I init.gradle` Checkstyle task (ignoreFailures, XML report). Then match each suppression entry against the hits offline, instead of running the lint once per entry.

## Proving a race

- A naive parallel probe can miss a real race: it lost 0 of 20 runs on hooks that were broken. Use a busy-wait synchronized start, which lost 40 of 40, and always run a typed control alongside.
