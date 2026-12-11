#!/usr/bin/env bash
# 编译并测试 LobbyRelay（A 模式大厅/转发服务器）。
set -euo pipefail

cd "$(dirname "$0")/.."
ROOT="$(pwd)"
JDK="$ROOT/tools/jdk/jdk-17.0.2+8"
if [ -x "$JDK/bin/javac" ]; then
    JAVAC="$JDK/bin/javac"
    JAR="$JDK/bin/jar"
    JAVA="$JDK/bin/java"
else
    JAVAC="javac"
    JAR="jar"
    JAVA="java"
fi

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEP=';' ;;
    *) SEP=':' ;;
esac

rm -rf server/out server/testout
mkdir -p server/out
"$JAVAC" --release 17 -encoding UTF-8 -Xlint:all -d server/out server/src/LobbyRelay.java
"$JAR" --create --file server/lobby-server.jar --main-class LobbyRelay -C server/out .

mkdir -p server/testout
"$JAVAC" --release 17 -encoding UTF-8 -cp server/out -d server/testout server/test/LobbyRelayTest.java
"$JAVA" -cp "server/out${SEP}server/testout" LobbyRelayTest

echo "server build ok: server/lobby-server.jar"
