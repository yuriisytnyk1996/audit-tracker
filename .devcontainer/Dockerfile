# Devcontainer image: every tool from mise.toml plus Claude Code, with no way to become root.
# To update the base image, replace the digest with the current one for the trixie tag.
FROM mcr.microsoft.com/devcontainers/base:trixie@sha256:41ff7ce12ec45f2704f27a6e091831186ad922ec8112e6339425bfefdf5a70f9

RUN rm /etc/sudoers.d/vscode

USER vscode

ENV PATH="/home/vscode/.local/share/mise/shims:/home/vscode/.local/bin:${PATH}"
ENV MISE_TRUSTED_CONFIG_PATHS="/workspace"

RUN set -eu; \
  version=v2026.8.4; \
  case "$(uname -m)" in \
    aarch64) arch=arm64; sha=9cb1227dd27a11c0895374b8ea4e07fb9ff73c32451267d07f2ae84db07bda0e ;; \
    x86_64) arch=x64; sha=00ea78fa93b4f6372d221501a06336d515b0e0f47f99a0d1c4883ce05e01074e ;; \
    *) echo "Unsupported architecture: $(uname -m)" >&2; exit 1 ;; \
  esac; \
  mkdir -p ~/.local/bin ~/.config/mise; \
  curl -fsSL --retry 3 -o ~/.local/bin/mise "https://github.com/jdx/mise/releases/download/$version/mise-$version-linux-$arch"; \
  echo "$sha  $HOME/.local/bin/mise" | sha256sum --check --quiet; \
  chmod +x ~/.local/bin/mise; \
  echo 'eval "$("$HOME/.local/bin/mise" activate bash)"' >> ~/.bashrc

COPY --chown=vscode:vscode mise.toml /home/vscode/.config/mise/config.toml
RUN mise install

# The installer verifies the binary's checksum; Claude then updates itself.
# A new claude-config volume copies its owner from ~/.claude, so it must exist here.
RUN set -eu; \
  mkdir -p ~/.claude; \
  curl -fsSL --retry 3 -o /tmp/install-claude.sh https://claude.ai/install.sh; \
  bash /tmp/install-claude.sh; \
  rm /tmp/install-claude.sh
