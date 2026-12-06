#!/bin/sh
mkdir -p out
javac -d out src/library/*.java || exit 1
java -cp out library.Main
