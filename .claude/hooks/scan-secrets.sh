#!/usr/bin/env bash
# Claude Code hook: keeps secrets that Gitleaks detects out of Claude's context.
# UserPromptSubmit and PreToolUse are blocked; PostToolUse (Bash) has its output hidden.
# PostToolBatch catches the rest (failed commands, other tools) by stopping Claude's turn.
# If the scan itself fails, the action is blocked too.
# No `set -e`: only exit code 2 blocks, so an early exit 1 would let the action through.
set -uo pipefail

# Claude may start outside a mise shell, for example from the IDE
export PATH="$HOME/.local/share/mise/shims:$HOME/.local/bin:$PATH"

scan() { gitleaks stdin --redact --no-banner --log-level error >/dev/null; }

block() {
  echo "Blocked: Gitleaks found a secret in $1, or the scan failed." >&2
  exit 2
}

input=$(cat)
event=$(jq -er '.hook_event_name' <<<"$input") || block "the hook input"

if [[ "$event" == "PostToolUse" ]]; then
  if ! jq -r '.tool_response | .. | strings' <<<"$input" | scan; then
    # Must match the shape of the Bash tool's output
    cat <<'JSON'
{"hookSpecificOutput":{"hookEventName":"PostToolUse","updatedToolOutput":{"stdout":"Output hidden: Gitleaks found a secret in it, or the scan failed.","stderr":"","interrupted":false,"isImage":false}}}
JSON
  fi
  exit 0
fi

# This output can't be replaced, so stop before it is sent to the model
if [[ "$event" == "PostToolBatch" ]]; then
  if ! jq -r '.tool_calls[].tool_response | .. | strings' <<<"$input" | scan; then
    echo "Stopped: Gitleaks found a secret in tool output, or the scan failed. The output is still in this conversation: use /rewind to go back to before it, or /clear, before you continue." >&2
    exit 2
  fi
  exit 0
fi

jq -r '.prompt, .tool_input | .. | strings' <<<"$input" | scan || block "the prompt or tool input"

file=$(jq -r '.tool_input.file_path? // empty' <<<"$input") || block "the tool input"
if [[ -f "$file" ]]; then
  scan <"$file" || block "$file"
fi
