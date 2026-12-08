#!/bin/sh
# Build from source on first launch; run from the project directory.
set -eu
cd "$(dirname "$0")"
jar=target/abac-policy-engine-1.1.0-all.jar
if [ ! -f "$jar" ]; then
    if ! command -v mvn >/dev/null 2>&1; then
        echo 'Maven 3.8.6+ және JDK 17+ орнатыңыз. Содан кейін: mvn clean verify' >&2
        exit 1
    fi
    mvn -B -ntp verify
fi
exec java -Dfile.encoding=UTF-8 -jar "$jar" "$@"
