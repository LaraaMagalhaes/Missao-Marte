#!/usr/bin/env bash
# Compila a Fase 1 com javac. Uso: ./build.sh  ou  ./build.sh --run
set -euo pipefail
cd "$(dirname "$0")"

rm -rf out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java')
echo "Compilado em out/"

if [[ "${1:-}" == "--run" ]]; then
    java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out br.edu.unifor.missaomarte.Main
fi
