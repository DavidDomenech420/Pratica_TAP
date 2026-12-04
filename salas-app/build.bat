@echo off
if not exist out mkdir out
dir /s /b src\*.java tests\*.java tools\*.java > .fuentes.txt
javac -encoding UTF-8 -d out @.fuentes.txt
del .fuentes.txt
echo Compilado en out/
