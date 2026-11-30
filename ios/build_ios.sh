#!/bin/bash
# Pulse Music iOS Build Script
# Run this on macOS with Xcode installed

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

echo "=================================================="
echo " Building Pulse Music iOS"
echo "=================================================="

# Check for Xcode
if ! command -v xcodebuild &>/dev/null; then
    echo "Error: xcodebuild is not available (requires macOS)" >&2
    exit 1
fi

# Build the shared framework for iOS
echo "Building shared framework..."
./gradlew :shared:linkReleaseFrameworkIosArm64 --no-configuration-cache

# Build the iOS app
echo "Building iOS app..."
./scripts/build_ios.sh --ipa

echo "=================================================="
echo " Build complete! IPA at: dist/PulseMusic.ipa"
echo "=================================================="