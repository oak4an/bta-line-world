#!/bin/sh
# Builds the mod with plain javac, without Gradle. Needs JDK 17 or newer.
# Usage: build-tools/build.sh <bta-client.jar> <fabric-loader.jar> <halplibe.jar>
set -e
if [ "$#" -ne 3 ]; then
    echo "Usage: $0 <bta-client.jar> <fabric-loader.jar> <halplibe.jar>" >&2
    exit 1
fi
BTA=$(realpath "$1"); LOADER=$(realpath "$2"); HALPLIBE=$(realpath "$3")
cd "$(dirname "$0")/.."
T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
mkdir "$T/stubs" "$T/out"
# Minimal Mixin annotations for compiling only; they are not packaged.
javac -d "$T/stubs" $(find build-tools/stubs -name '*.java')
javac --release 17 -proc:none -encoding UTF-8 -cp "$BTA:$T/stubs:$LOADER:$HALPLIBE" -d "$T/out" $(find src/main/java -name '*.java')
cp -r src/main/resources/. "$T/out/"
cp LICENSE "$T/out/LICENSE_line-world"
VERSION="$(sed -n 's/^mod_version *= *//p' gradle.properties)+8.0.1"
sed -i "s/\${version}/$VERSION/; s/\${fabricloader}/0.18.4-bta.11/; s/\${java}/17/" "$T/out/fabric.mod.json"
mkdir -p build
jar cf "build/line-world-$VERSION.jar" -C "$T/out" .
echo "Built build/line-world-$VERSION.jar"
