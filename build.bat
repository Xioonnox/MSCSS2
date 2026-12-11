@echo off
REM Optional: rebuild the jar. Needs a JDK (javac).
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt || exit /b 1
jar cfe MSCSS.jar com.musicschool.Main -C out .
echo Built MSCSS.jar
