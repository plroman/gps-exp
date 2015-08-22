#! /bin/bash
# Compile the simulator

# Find the project directory absolute path
cd "$(dirname $0)"/..
dirProject="${PWD}"
cd "${OLDPWD}"

time javac -extdirs "${dirProject}"/lib $(find "${dirProject}"/src -name '*.java')
