#! /bin/bash
# Compile the simulator

# Global constants and functions
cd $(dirname "$0")
. global.sh
cd "${OLDPWD}"

javac -extdirs "${dirLib}"/ "${dirSrc}"/*/*.java
