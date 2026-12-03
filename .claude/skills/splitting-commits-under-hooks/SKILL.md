---
name: splitting-commits-under-hooks
description: Recipes and pitfalls for splitting a large commit into smaller ones or building commits in a separate worktree in this repo. Use when restaging files from another commit, keeping files out of a commit, editing NUL-bearing files, or verifying a split commit.
---

# Splitting commits

## Worktrees

- `git worktree add` into an existing empty directory works.
- Build commits in a separate worktree so the main checkout's dirty edits are never at risk. Address it with `git -C <abs path>`.

## Staging from another commit

- `git -C W restore --source=<sha> --staged --worktree -- <paths>` brings paths over from `<sha>` exactly.
- To keep a file out, add `':(exclude)<path>'` to the same restore. That leaves the file off disk too, so `check` really runs without it. Don't use `git rm --cached -f`: it needs `-f` and leaves the file on disk.
- Copying a file with Read+Write loses the exec bit. Run `chmod +x`, then confirm with `cmp` and `git ls-tree` (100755).

## Signing

- `commit.gpgsign=true` is set, and pinentry is curses, so a commit fails with "gpg: signing failed: No such file or directory" whenever the gpg-agent cache has expired. Check before committing with `echo x | gpg --batch --pinentry-mode error --clearsign >/dev/null`. If that fails, ask the user to unlock the agent from a real terminal. Never pass `--no-gpg-sign`.

## Moving a hunk to a later commit

- Make one fixup that removes the hunk from the earlier commit and another that re-adds it to the later commit. Confirm the re-add is byte-identical with an empty `git diff <before-remove> <after-re-add> -- <paths>`, then reword both commit messages (an `amend!` commit or a `--fixup=reword:` commit).

## NUL-bearing files

- Edit and Write refuse any file with a NUL byte in its first 8 KB, so use a scoped `perl -pi`.
- Count NULs with `tr -cd '\000' < f | wc -c`. `grep -c $'\x00'` is broken: bash cuts the string at the NUL, so it matches every line.
- `git diff --stat` shows a NUL file as `Bin` whenever either side still has the NUL. Use `git diff --text | cat -v` to see the change.

## Verifying each commit

- Run `timeout 1800 ./gradlew check --no-watch-fs > log 2>&1` per commit.
- A commit that changes no Java runs in seconds because `:test` is UP-TO-DATE. Gradle skips it legitimately: check the `> Task` lines in the log before trusting a short run.
- After the last commit, `git diff --stat <original> HEAD` must list only the deltas you added on purpose.
