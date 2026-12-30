#!/usr/bin/env bash
# Signs the Mixtape91 IPA with your Apple ID and installs it on a connected iPhone, using xtool.
# Run it in Linux or WSL:  tools/install-iphone.sh [path/to/Mixtape91-ios.ipa]
# The IPA comes from the "Mixtape91 Apple" GitHub workflow. See "macOS e iPhone" in README.md.
set -euo pipefail

XTOOL_VERSION=1.27.0
IPA=${1:-Mixtape91-ios.ipa}

if [[ ! -f $IPA ]]; then
  echo "IPA not found: $IPA" >&2
  echo "Usage: $0 [path/to/Mixtape91-ios.ipa]" >&2
  exit 1
fi

# WSL has no FUSE by default, which AppImages otherwise need
export APPIMAGE_EXTRACT_AND_RUN=1

if command -v xtool >/dev/null; then
  XTOOL=$(command -v xtool)
else
  ARCH=$(uname -m)
  case $ARCH in
    x86_64) SHA=7cab2f13ae19225909b64b3a82db4018f360ce54dd75f59de6865e64ea025ef3 ;;
    aarch64) SHA=61cc885a6c7bf89850f7a3d16713da3a772afa06a091cf381b94d15bdfb5ce33 ;;
    *) echo "xtool has no build for $ARCH" >&2; exit 1 ;;
  esac
  XTOOL="$HOME/.local/share/mixtape91/xtool-$XTOOL_VERSION"
  if [[ ! -x $XTOOL ]]; then
    echo "Downloading xtool $XTOOL_VERSION..."
    mkdir -p "$(dirname "$XTOOL")"
    curl -fL -o "$XTOOL.part" \
      "https://github.com/xtool-org/xtool/releases/download/$XTOOL_VERSION/xtool-$ARCH.AppImage"
    echo "$SHA  $XTOOL.part" | sha256sum --check --quiet
    chmod +x "$XTOOL.part"
    mv "$XTOOL.part" "$XTOOL"
  fi
fi

# xtool asks for the Apple ID, password and 2FA code itself; nothing is stored here
if [[ $("$XTOOL" auth status) != "Logged in"* ]]; then
  "$XTOOL" auth login
fi

echo "Connect the iPhone by USB, unlock it and tap Trust."
"$XTOOL" devices
"$XTOOL" install "$IPA"
