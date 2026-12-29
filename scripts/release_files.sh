#!/bin/sh
# Collects the text and the files of a release.
# Usage: sh scripts/release_files.sh <tag> <folder with the files of the CI run> <new folder for the result>
set -eu
tag=$1 ci=$2 out=$3
version=${tag#v}

# The first version in pom.xml is the one of the project
if ! grep -m 1 '<version>' backend/pom.xml | grep -qF "<version>$version</version>"; then
    echo "backend/pom.xml does not have version $version" >&2
    exit 1
fi

mkdir -p "$out/files"
awk -v version="$version" '/^## / { found = ($2 == version); next } found' CHANGELOG.md > "$out/notes.md"
if ! grep -q '[^[:space:]]' "$out/notes.md"; then
    echo "CHANGELOG.md has no entry for $version" >&2
    exit 1
fi

python3 scripts/traceability.py > "$out/files/requirements.md"
cp "$ci/components/application.cdx.json" "$out/files/components.cdx.json"
tar -czf "$out/files/test-report.tar.gz" -C "$ci" test-reports
