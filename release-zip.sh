#!/usr/bin/env bash
# Builds the release zip into target/release/ and starts what's in it.
#
#   ./release-zip.sh
#
# The zip holds faux-person-jpa-<version>/: the jar, lib/ (the jars its
# manifest names), LICENSE and NOTICE. The tests run first. Then the zip is
# unpacked into a temporary folder and the jar inside it is started, saving
# a few people to an in-memory database, so the asset itself is known to run.
set -euo pipefail
cd "$(dirname "$0")"

version=$(mvn -q -B help:evaluate -Dexpression=project.version -DforceStdout)
case "$version" in
  *-SNAPSHOT) echo "pom.xml is at $version; set a release version first." >&2; exit 1 ;;
esac

name="faux-person-jpa-$version"
out=target/release
echo "Testing and building $version ..."
mvn -q -B clean verify
rm -rf "$out"
mkdir -p "$out/$name"
cp "target/$name.jar" LICENSE NOTICE "$out/$name/"
cp -R target/lib "$out/$name/lib"
(cd "$out" && zip -q -r -X "$name.zip" "$name" && rm -rf "$name")

echo "Starting the jar from the zip ..."
check=$(mktemp -d)
trap 'rm -rf "$check"' EXIT
unzip -q "$out/$name.zip" -d "$check"
result=$(cd "$check" && java -jar "$name/$name.jar" -n 5 --seed 1 --db "jdbc:h2:mem:release-check" 2>&1)
echo "$result"
echo "$result" | grep -q "^saved 5 people" || { echo "The zip's jar didn't save 5 people." >&2; exit 1; }

(cd "$out" && shasum -a 256 "$name.zip" > SHA256SUMS)
echo "Wrote $out/$name.zip and $out/SHA256SUMS"
