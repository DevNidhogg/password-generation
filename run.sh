#!/bin/sh
set -eu
cd "$(dirname "$0")"
[ -f dist/app.jar ] || sh scripts/build.sh
exec java -jar dist/app.jar
