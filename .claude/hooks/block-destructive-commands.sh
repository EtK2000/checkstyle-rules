#!/usr/bin/env bash
# PreToolUse(Bash) hook: deny destructive operations Claude shouldn't run on its own.
#
# Project rules:
#   * git is whitelisted, not blacklisted. Only read-only inspection plus
#     `git mv` / `git rm` are allowed. Everything else (commit, push, add,
#     fetch, stash, reset, clean, checkout, restore, merge, rebase, pull, ...)
#     is denied. See process_git_invocation below.
#   * Plain `mv` is blocked. Use `git mv` inside the repo; outside the repo
#     this hook has no business moving files.
#
# When blocked, the user can run the command themselves. There is no escape hatch.
#
# Known limitations (the hook is a regex lexer, not a shell parser):
#   * Variable indirection (`c=status; git $c`).
#   * Two-step concealment via filesystem write + read.
#   * Payloads inside $(...) / `...` that the unwrap pass doesn't reach,
#     e.g. `bash -c "$(echo git stash)"` unwraps to `$(echo git stash)`,
#     and git is only seen in command position, never as `echo`'s argument.
#   * Wrappers the git check doesn't know (`script`, `ssh`, `parallel`, an
#     alias or shell function), and wrapper options missing from the
#     WRAPPER_VALUE_OPTS_* lists.
#   * Inline interpreter payloads beyond the Python deletion calls handled
#     below, e.g. `ruby -e 'File.delete(...)'`, `node -e 'fs.unlinkSync(...)'`,
#     `python -c 'os.rename(...)'`.

set -uo pipefail

command -v jq >/dev/null 2>&1 || exit 0

input=$(cat)
cmd=$(printf '%s' "$input" | jq -r '.tool_input.command // empty')
[[ -z "$cmd" ]] && exit 0

# === Unwrap pass ===
# Pull payloads out of `bash -c '...'`, `node -e "..."`, `python -c '...'`, etc., so
# the quote-strip pass doesn't erase the inner command before regex matching.
# ANSI-C `$'...'` is normalized to `'...'`. One pass only. Nested wrappers don't
# fully unwrap. `eval` is hard-blocked below; not unwrapped here.
unwrapped=$(printf '%s' "$cmd" \
  | sed -E "s/[\$]'/'/g" \
  | sed -E "s/(bash|sh|zsh|dash|ksh)[[:space:]]+-c[[:space:]]+'([^']*)'/\2/g" \
  | sed -E "s/(bash|sh|zsh|dash|ksh)[[:space:]]+-c[[:space:]]+\"([^\"]*)\"/\2/g" \
  | sed -E "s/(node|nodejs)[[:space:]]+-e[[:space:]]+'([^']*)'/\2/g" \
  | sed -E "s/(node|nodejs)[[:space:]]+-e[[:space:]]+\"([^\"]*)\"/\2/g" \
  | sed -E "s/(python|python3|ruby|perl)[[:space:]]+-c[[:space:]]+'([^']*)'/\2/g" \
  | sed -E "s/(python|python3|ruby|perl)[[:space:]]+-c[[:space:]]+\"([^\"]*)\"/\2/g")

# === Quote-strip pass ===
# Replace each quoted string with single placeholder `X` so tokenization downstream
# preserves argument count (flags that take a value still consume one token).
stripped=$(printf '%s' "$unwrapped" | sed -E "s/'[^']*'/X/g" | sed -E 's/"[^"]*"/X/g')

deny() {
  jq -nc --arg reason "$1" '{
    hookSpecificOutput: {
      hookEventName: "PreToolUse",
      permissionDecision: "deny",
      permissionDecisionReason: $reason
    }
  }'
  exit 0
}

has() { printf '%s' "$stripped" | grep -Eq "$1"; }

# ============================================================================
# eval: runs a constructed string the hook can't lex.
# ============================================================================
if has '(^|[^[:alnum:]_-])eval([[:space:]]|$)'; then
  deny "I cannot run 'eval'. It executes a constructed string the hook can't lex."
fi

# ============================================================================
# Shell receiving code from outside the command line.
# ============================================================================
if has '\|[[:space:]]*(bash|sh|zsh|dash|ksh)([[:space:]]|$)' \
   || has '(^|[^[:alnum:]_-])(bash|sh|zsh|dash|ksh)[[:space:]]+([^;|&]*[[:space:]])?(<<|<\()'; then
  deny "I cannot run a shell taking code from a pipe / heredoc / here-string / process substitution. It's a channel the hook can't inspect. Run the intended command directly instead."
fi

# ============================================================================
# --no-verify: fix the underlying check, don't skip it.
# Miss: `-n` short form is intentionally not caught (means different things
# to different subcommands). `git -c core.hooksPath=/dev/null` is covered by
# the git unknown-global-flag deny below.
# ============================================================================
if has '(^|[[:space:]])--no-verify([[:space:]]|$)'; then
  deny "I cannot run with --no-verify. Fix the underlying check rather than skipping it."
fi

# ============================================================================
# Git whitelist.
# Per `git ...` invocation: skip the safe global flags, dispatch on subcommand.
# ============================================================================
process_git_invocation() {
  local invocation="$1"
  local -a tokens
  read -ra tokens <<< "$invocation"
  local i=0 tok subcmd=""
  while ((i < ${#tokens[@]})); do
    tok="${tokens[i]}"
    case "$tok" in
      --no-pager|-p|-P|--paginate|--no-paginate)
        ((i += 1))
        ;;
      -*)
        deny "I cannot run 'git $tok ...'. Only paging flags (--no-pager, --paginate / --no-paginate, -p, -P) are allowed."
        ;;
      *)
        subcmd="$tok"
        break
        ;;
    esac
  done

  # Bare `git` or `git` with only paging flags is harmless, so allow.
  [[ -z "$subcmd" ]] && return

  local -a sub_args=()
  if ((${#tokens[@]} > i + 1)); then
    sub_args=("${tokens[@]:$((i + 1))}")
  fi
  local arg

  case "$subcmd" in
    stash)
      deny "I cannot run 'git stash' (any subcommand). Alternatives: 'git show HEAD:<path>' to read a file's committed version, 'git diff' to see what changed, and file paths / task ordering / 'git log' to judge whether a failure pre-existed."
      ;;
    branch)
      if ((${#sub_args[@]} > 0)); then
        for arg in "${sub_args[@]}"; do
          case "$arg" in
            -d|-D|--delete)
              deny "I cannot delete branches."
              ;;
          esac
        done
      fi
      ;;
    tag)
      if ((${#sub_args[@]} > 0)); then
        for arg in "${sub_args[@]}"; do
          case "$arg" in
            -d|--delete)
              deny "I cannot delete tags."
              ;;
          esac
        done
      fi
      ;;
    reflog)
      if ((${#sub_args[@]} > 0)); then
        case "${sub_args[0]}" in
          expire|delete)
            deny "I cannot run 'git reflog ${sub_args[0]}'."
            ;;
        esac
      fi
      ;;
    worktree)
      if ((${#sub_args[@]} > 0)) && [[ "${sub_args[0]}" != "list" ]]; then
        deny "I cannot run 'git worktree ${sub_args[0]}'. Only 'git worktree list' is allowed."
      fi
      ;;
    status|diff|log|show|blame|ls-files|ls-tree|rev-parse|cat-file|grep|describe|mv|rm|for-each-ref|check-ignore|name-rev|shortlog|verify-commit|verify-tag)
      :  # allowed inspection / pre-approved mutation
      ;;
    *)
      deny "I cannot run 'git $subcmd'. Only relevant read-only inspection (status/diff/log/show/blame/...) and 'git mv'/'git rm' are allowed."
      ;;
  esac
}

# Value-taking options of the wrappers below, where the value can be a separate
# token. A wrapper option missing from these lists makes its value read as the
# command word, which hides a git invocation behind it.
readonly WRAPPER_VALUE_OPTS_env=" -u -C -P --unset --chdir "
readonly WRAPPER_VALUE_OPTS_exec=" -a "
readonly WRAPPER_VALUE_OPTS_nice=" -n --adjustment "
readonly WRAPPER_VALUE_OPTS_timeout=" -s -k --signal --kill-after "
readonly WRAPPER_VALUE_OPTS_xargs=" -I -J -L -n -P -R -S -s -E -e -d -a --max-args --max-lines --max-procs --max-chars --delimiter --arg-file --eof --replace "
readonly WRAPPER_VALUE_OPTS_stdbuf=" -i -o -e --input --output --error "
readonly WRAPPER_VALUE_OPTS_sudo=" -u -g -C -h -p -U -r -t -T -D --user --group --close-from --host --prompt --other-user --role --type --command-timeout --chdir "
readonly WRAPPER_VALUE_OPTS_doas=" -u -C "
readonly WRAPPER_VALUE_OPTS_watch=" -n -d --interval --differences "
readonly WRAPPER_VALUE_OPTS_caffeinate=" -t -w "
readonly WRAPPER_VALUE_OPTS_time=" -o "

# A redirection token; group 2 is its target when attached (`2>/dev/null`).
readonly REDIRECT_RE='^[0-9]*(>>?|<<?<?|>\||<>)(.*)$'

# Dispatches the git invocation a segment runs, if any. The command word is
# found past the prefixes that still run it: assignments (`GIT_EDITOR=x git`),
# redirections, keywords (`then git`, `! git`, `{ git`) and wrapper commands
# (`command`, `env`, `exec`, `nice`, `xargs`, ...), each with its own options.
process_segment() {
  local -a tokens
  read -ra tokens <<< "$1"
  local count=${#tokens[@]} i=0 tok name wrapper="" opts
  while ((i < count)); do
    tok="${tokens[i]//\\/}"
    # Backslashes removed, then the basename, so `\git`, `g\it` and
    # `/usr/bin/git` all read as `git`, the word the shell runs.
    name="${tok##*/}"
    if [[ "$tok" =~ ^[A-Za-z_][A-Za-z0-9_]*= ]]; then
      ((i += 1))
      continue
    fi
    if [[ "$tok" =~ $REDIRECT_RE ]]; then
      [[ -z "${BASH_REMATCH[2]}" ]] && ((i += 1))
      ((i += 1))
      continue
    fi
    case "$name" in
      '!'|'{'|if|then|do|else|elif|while|until|coproc|builtin|nohup|chronic|unbuffer)
        ((i += 1))
        ;;
      command)
        [[ "${tokens[i + 1]:-}" == -v || "${tokens[i + 1]:-}" == -V ]] && return
        ((i += 1))
        [[ "${tokens[i]:-}" == -p ]] && ((i += 1))
        ;;
      env|exec|nice|timeout|xargs|stdbuf|sudo|doas|watch|caffeinate|time)
        wrapper="$name"
        opts="WRAPPER_VALUE_OPTS_$name"
        ((i += 1))
        while ((i < count)) && [[ "${tokens[i]}" == -* ]]; do
          tok="${tokens[i]}"
          ((i += 1))
          [[ "$tok" == -- ]] && break
          if [[ "$name" == env && ( "$tok" == -S* || "$tok" == --split-string* ) ]]; then
            deny "I cannot run 'env $tok'. It splits a string into a command the hook can't lex."
          fi
          [[ "${!opts}" == *" $tok "* ]] && ((i += 1))
        done
        if [[ "$name" == timeout ]] && ((i < count)); then
          ((i += 1))
        fi
        ;;
      git)
        if [[ "$wrapper" == xargs ]] && ((i + 1 >= count)); then
          deny "I cannot run 'xargs git' with the subcommand coming from stdin. Run the git command directly."
        fi
        process_git_invocation "${tokens[*]:$((i + 1))}"
        return
        ;;
      *)
        return
        ;;
    esac
  done
}

# The command as the git check reads it. Line continuations are joined. A quoted
# word with no blanks or shell syntax is unquoted (`"git" stash`, `g'i't`), other
# single-quoted strings become `X`, and so do double-quoted strings without a
# substitution in them. One with `$(...)` or a backtick keeps its content, since
# the substitution still runs. Statement boundaries, `$(`, backticks and find's
# `-exec` family then split the command into one segment per line.
git_view=$(printf '%s' "$unwrapped" \
  | sed -E -e ':a' -e '/\\$/{N;s/\\\n/ /;ba' -e '}' \
  | sed -E "s/'([^'[:space:];|&()<>\`\"\$]*)'/\1/g" \
  | sed -E 's/"([^"[:space:];|&()<>`$'"'"']*)"/\1/g' \
  | sed -E "s/'[^']*'/X/g" \
  | sed -E 's/"([^"`$]|\$[^("])*\$?"/X/g' \
  | sed -E 's/"//g' \
  | sed -E 's/([<>])&/\1/g' \
  | sed -E 's/(^|[[:space:]])-(exec|execdir|ok|okdir)([[:space:]]|$)/\1;\3/g' \
  | tr ';|&()`' '\n\n\n\n\n\n')

while IFS= read -r segment; do
  process_segment "$segment"
done <<< "$git_view"

# ============================================================================
# File deletion: rm / unlink / find / shred / dd / truncate / Python deletion calls.
# ============================================================================
# rm: carve-outs for `git rm`, `npm rm`, `pnpm rm` (index/package removal).
rm_check=$(printf '%s' "$stripped" | sed -E 's/(^|[^[:alnum:]_-])(git|npm|pnpm)[[:space:]]+rm([[:space:]]|$)/\1\2 X /g')
if printf '%s' "$rm_check" | grep -Eq '(^|[^[:alnum:]_-])rm[[:space:]]'; then
  deny "I cannot run 'rm'. Use 'git rm' for tracked files; for untracked files, ask the user to delete them."
fi

if has '(^|[^[:alnum:]_-])unlink[[:space:]]'; then
  deny "I cannot run 'unlink'. Use 'git rm' for tracked files; for untracked files, ask the user to delete them."
fi

if has '(^|[^[:alnum:]_-])find[[:space:]][^;|&]*(-delete([^[:alnum:]_-]|$)|-exec(dir)?[[:space:]]+(rm|unlink)([^[:alnum:]_-]|$))'; then
  deny "I cannot run a find with -delete or -exec/-execdir rm/unlink."
fi

if has '(^|[^[:alnum:]_-])shred[[:space:]]'; then
  deny "I cannot run 'shred'."
fi

if has '(^|[^[:alnum:]_-])dd[[:space:]][^;|&]*of=' \
   && ! has '(^|[^[:alnum:]_-])dd[[:space:]][^;|&]*of=/dev/null([^[:alnum:]_-]|$)'; then
  deny "I cannot run 'dd' with an of= target. It's easy to clobber the wrong device or file."
fi

if has '(^|[^[:alnum:]_-])truncate[[:space:]][^;|&]*-s[[:space:]]+0([^[:alnum:]_-]|$)'; then
  deny "I cannot run 'truncate -s 0'. It zeros out a file's contents."
fi

# Python deletion calls: os.remove / os.removedirs / shutil.rmtree, plus the
# method forms `.unlink(` / `.rmdir(` (os.unlink, pathlib's Path.unlink/rmdir).
# Matched against $unwrapped rather than $stripped, so a payload the unwrap pass
# doesn't reach still gets seen: `python3.13 -c ...`, `python -B -c ...`, and
# heredocs all keep the call text verbatim in the command string.
# The trailing `(` is required, which keeps `grep os.remove foo.py` allowed, and
# `os.` must be preceded by a non-identifier char so `videos.remove(x)` (list
# removal) doesn't trip it.
# Miss: `from os import remove; remove(p)`, since bare `remove(` is far too common
# to blacklist.
if printf '%s' "$unwrapped" \
   | grep -Eq '(^|[^[:alnum:]_.])(os\.(remove|removedirs)|shutil\.rmtree)[[:space:]]*\(|\.(unlink|rmdir)[[:space:]]*\('; then
  deny "I cannot delete files from Python (os.remove / os.unlink / os.removedirs / shutil.rmtree / Path.unlink / Path.rmdir). Use 'git rm' for tracked files; for untracked files, ask the user to delete them."
fi

# ============================================================================
# mv: never allowed. Use 'git mv' inside the repo; outside the repo this hook has no
# business moving files.
# ============================================================================
mv_stripped=$(printf '%s' "$stripped" | sed -E 's/(^|[^[:alnum:]_-])git[[:space:]]+mv([[:space:]]|$)/\1git X /g')
if printf '%s' "$mv_stripped" | grep -Eq '(^|[^[:alnum:]_-])mv[[:space:]]'; then
  deny "I cannot run plain 'mv'. Use 'git mv' for renames inside the repo; this hook never moves files outside it."
fi

exit 0