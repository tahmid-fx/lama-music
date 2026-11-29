#!/usr/bin/env bash
#
# Build, rebrand, sign and checksum a Lama Music release from the LastWave-Native source.
#
# v6.1.2 and later are source builds (the Convx interface port lives in app/src), so the
# apktool path in scripts/release.sh no longer applies. This script wraps the Gradle flow:
#
#   decode-free:    upstream source tree -> Gradle release build -> rename -> sign -> verify
#
# Usage:
#   scripts/build-source.sh --version 6.1.2 [--version-code 62] [--src work/src/lastwave-5.3.0]
#
# Requirements (all local, nothing is uploaded):
#   * JDK 21, android-sdk/ with platform 37, build-tools 37, NDK 28.x, CMake 3.22.1
#   * keys/lamamusic-release.keystore + keys/keystore-password.txt (never committed)
#   * work/src/<upstream tree> and work/brand/out (icons from scripts/logo.mjs + adaptive.mjs)
#
# It never commits, tags or uploads. Steps 4-6 of AGENTS.md stay manual.

set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION=""
VERSION_CODE=""
SRC="$ROOT/work/src/lastwave-5.3.0"
SKIP_REBRAND=0

usage() {
  sed -n '3,20p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'
  cat <<'EOF'

Flags:
  --version <x.y.z>     versionName to build (required)
  --version-code <n>    versionCode; defaults to the current value + 1
  --src <dir>           upstream source tree (default: work/src/lastwave-5.3.0)
  --no-rebrand          skip the icon/string pass (UI-only rebuild)
  -h, --help            this text
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --version) VERSION="${2:-}"; shift 2 ;;
    --version-code) VERSION_CODE="${2:-}"; shift 2 ;;
    --src) SRC="${2:-}"; shift 2 ;;
    --no-rebrand) SKIP_REBRAND=1; shift ;;
    -h|--help) usage; exit 0 ;;
    *) echo "unknown argument: $1" >&2; usage >&2; exit 2 ;;
  esac
done

[[ -n "$VERSION" ]] || { echo "--version is required" >&2; exit 2; }
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "--version must look like 6.1.2" >&2; exit 2; }

GRADLE_FILE="$SRC/app/build.gradle.kts"
KEYSTORE="$ROOT/keys/lamamusic-release.keystore"
KEYPASS_FILE="$ROOT/keys/keystore-password.txt"

[[ -f "$GRADLE_FILE" ]] || { echo "not a source tree: $GRADLE_FILE" >&2; exit 1; }
[[ -f "$KEYSTORE" ]] || { echo "missing keystore: $KEYSTORE" >&2; exit 1; }
[[ -f "$KEYPASS_FILE" ]] || { echo "missing keystore password file: $KEYPASS_FILE" >&2; exit 1; }

if [[ -z "$VERSION_CODE" ]]; then
  CURRENT_CODE="$(grep -oE 'versionCode = [0-9]+' "$GRADLE_FILE" | head -1 | grep -oE '[0-9]+')"
  VERSION_CODE=$((CURRENT_CODE + 1))
fi

echo "==> Lama Music $VERSION (versionCode $VERSION_CODE) from $SRC"

# ---- 1. version bump -------------------------------------------------------
perl -pi -e "s/versionCode = [0-9]+/versionCode = $VERSION_CODE/" "$GRADLE_FILE"
perl -pi -e "s/versionName = \"[^\"]*\"/versionName = \"$VERSION\"/" "$GRADLE_FILE"
echo "    version set: $(grep -oE 'versionCode = [0-9]+' "$GRADLE_FILE" | head -1), $(grep -oE 'versionName = \"[^\"]*\"' "$GRADLE_FILE" | head -1)"

# ---- 2. rebrand ------------------------------------------------------------
if [[ "$SKIP_REBRAND" -eq 0 ]]; then
  if [[ -d "$ROOT/work/brand/out" ]]; then
    bun "$ROOT/scripts/rebrand-source.mjs" "$SRC" "$ROOT/work/brand/out" --apply
  else
    echo "    work/brand/out missing - skipping icons (run scripts/logo.mjs first)" >&2
  fi
fi

# ---- 3. build --------------------------------------------------------------
export JAVA_HOME="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home}"
export ANDROID_HOME="${ANDROID_HOME:-$ROOT/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export RELEASE_STORE_FILE="$KEYSTORE"
export RELEASE_STORE_PASSWORD="$(cat "$KEYPASS_FILE")"
export RELEASE_KEY_PASSWORD="$(cat "$KEYPASS_FILE")"
export RELEASE_KEY_ALIAS=lamamusic

echo "==> gradle :app:assembleRelease"
(cd "$SRC" && ./gradlew :app:assembleRelease --console=plain --no-configuration-cache)

BUILT="$SRC/app/build/outputs/apk/release/app-release.apk"
[[ -f "$BUILT" ]] || { echo "build produced no APK" >&2; exit 1; }

# ---- 4. package ------------------------------------------------------------
mkdir -p "$ROOT/out"
ARTIFACT="$ROOT/out/LamaMusic-v${VERSION}-universal.apk"
cp "$BUILT" "$ARTIFACT"

# ---- 5. verify -------------------------------------------------------------
echo "==> verifying"
"$ROOT/tools/aapt2/aapt2" dump badging "$ARTIFACT" | sed -n '1p'
java -jar "$ROOT/tools/uber-apk-signer.jar" -y -a "$ARTIFACT" 2>&1 |
  grep -E "zipalign verified|signature verified" || { echo "signature verification failed" >&2; exit 1; }

SIZE="$(stat -f%z "$ARTIFACT" 2>/dev/null || stat -c%s "$ARTIFACT")"
SHA="$(shasum -a 256 "$ARTIFACT" | awk '{print $1}')"

cat <<EOF

==> release values (paste into the GitHub release)
    file     : $(basename "$ARTIFACT")
    version  : $VERSION / versionCode $VERSION_CODE
    size     : $SIZE bytes
    sha256   : $SHA
EOF
