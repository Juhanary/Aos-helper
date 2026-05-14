#!/bin/sh
# Apache Maven Wrapper startup script for Unix-like systems

set -eu

DIR=$(dirname "$(readlink -f "$0" 2>/dev/null || realpath "$0" 2>/dev/null || echo "$0")")
PROPS="$DIR/.mvn/wrapper/maven-wrapper.properties"
[ -r "$PROPS" ] || { echo "Missing $PROPS" >&2; exit 1; }

DIST_URL=$(sed -n 's/^distributionUrl=//p' "$PROPS")
[ -n "$DIST_URL" ] || { echo "distributionUrl missing" >&2; exit 1; }

NAME=$(basename "$DIST_URL" .zip | sed 's/-bin$//')
HOME_DIR="${HOME:-$USERPROFILE}/.m2/wrapper/dists/$NAME"
MVN_BIN="$HOME_DIR/bin/mvn"

if [ ! -x "$MVN_BIN" ]; then
    mkdir -p "${HOME:-$USERPROFILE}/.m2/wrapper/dists"
    TMP=$(mktemp -t mvnw.XXXXXX) || exit 1
    if command -v curl >/dev/null; then
        curl -fsSL -o "$TMP" "$DIST_URL"
    else
        wget -q -O "$TMP" "$DIST_URL"
    fi
    (cd "${HOME:-$USERPROFILE}/.m2/wrapper/dists" && unzip -q "$TMP")
    rm -f "$TMP"
    chmod +x "$MVN_BIN"
fi

exec "$MVN_BIN" "$@"
