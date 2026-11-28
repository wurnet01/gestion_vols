#!/bin/sh
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
echo "Compilation terminée -> ./out"
