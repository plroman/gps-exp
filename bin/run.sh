#! /bin/bash

# ./compile.sh

# Add the simulator directory to the classpath
export CLASSPATH="${CLASSPATH}:$PWD/src"

# Add the necessary libraries to the classpath
for jar in "$PWD"/lib/*.jar; do
    echo "${CLASSPATH}" | grep -q "${jar}"
    [[ $? -ne 0 ]] && export CLASSPATH="${CLASSPATH}:${jar}"
done

java peersim.Simulator debug.cfg
