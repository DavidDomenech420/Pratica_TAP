#!/bin/sh
# Compila todo el proyecto en el directorio out/
mkdir -p out
find src tests tools -name "*.java" > .fuentes.txt
javac -encoding UTF-8 -d out @.fuentes.txt
rm .fuentes.txt
echo "Compilado en out/"
