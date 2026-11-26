#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p build/classes build/test dist
javac -encoding UTF-8 -d build/classes src/main/java/*.java
javac -encoding UTF-8 -cp build/classes -d build/test src/test/java/*.java
java -cp build/classes:build/test RegressionTest
jar --create --file dist/app.jar --main-class Desktop -C build/classes .
