#!/bin/sh
# Optional: rebuild the jar. Needs a JDK (javac).
set -e
mkdir -p out && find src -name '*.java' > sources.txt
javac -d out @sources.txt
jar cfe MSCSS.jar com.musicschool.Main -C out .
echo "Built MSCSS.jar"
