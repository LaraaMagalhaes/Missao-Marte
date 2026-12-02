#!/usr/bin/env bash
# Compila a versão original (Fase 0) com javac. Uso: ./build.sh  ou  ./build.sh --run
set -euo pipefail
cd "$(dirname "$0")"

rm -rf out
javac --release 17 -encoding UTF-8 -d out src/*.java
echo "Compilado em out/"

if [[ "${1:-}" == "--run" ]]; then
    java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main
fi
