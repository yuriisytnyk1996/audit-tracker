#!/usr/bin/env bash
# Runs once inside a new devcontainer: installs mise, every tool from mise.toml, then Claude Code.
set -euo pipefail

version="v2026.8.4"
case "$(uname -m)" in
  aarch64) arch=arm64 sha=9cb1227dd27a11c0895374b8ea4e07fb9ff73c32451267d07f2ae84db07bda0e ;;
  x86_64) arch=x64 sha=00ea78fa93b4f6372d221501a06336d515b0e0f47f99a0d1c4883ce05e01074e ;;
  *) echo "Unsupported architecture: $(uname -m)" >&2; exit 1 ;;
esac

mise="$HOME/.local/bin/mise"
mkdir -p "$(dirname "$mise")"
curl -fsSL --retry 3 -o "$mise.tmp" \
  "https://github.com/jdx/mise/releases/download/$version/mise-$version-linux-$arch"
echo "$sha  $mise.tmp" | sha256sum --check --quiet
chmod +x "$mise.tmp"
mv "$mise.tmp" "$mise"

cd "$(dirname "$0")/.."
"$mise" trust --quiet
"$mise" install

# Terminals pick up the tools and JAVA_HOME from here
activate='eval "$("$HOME/.local/bin/mise" activate bash)"'
grep -qxF "$activate" "$HOME/.bashrc" || echo "$activate" >> "$HOME/.bashrc"

# The volume is created as root, but Claude runs as vscode
sudo chown vscode:vscode "$HOME/.claude"

# The installer verifies the binary's checksum; Claude then updates itself
curl -fsSL https://claude.ai/install.sh | bash
