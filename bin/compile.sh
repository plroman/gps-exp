#! /bin/bash
# Compile the sources

# Find the project directory absolute path
cd "$(dirname $0)"/..
dirProject="${PWD}"
cd "${OLDPWD}"

javac -extdirs "${dirProject}"/lib $(find "${dirProject}"/src -name '*.java')
