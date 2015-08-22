#! /bin/bash
# Run the simulator with the given configuration file

# Verify the number of arguments
if [[ $# -lt 1 ]]; then
    echo "Missing argument: configuration file" >&2
    exit 2
fi

# Find the project directory absolute path
cd "$(dirname $0)"/..
dirProject="${PWD}"
cd "${OLDPWD}"

# Add the simulator directory to the classpath
export CLASSPATH="${CLASSPATH}:${dirProject}/src"

# Add the necessary libraries to the classpath
for jar in "${dirProject}"/lib/*.jar; do
    echo "${CLASSPATH}" | grep -q "${jar}"
    [[ $? -ne 0 ]] && export CLASSPATH="${CLASSPATH}:${jar}"
done

time java peersim.Simulator "$1"
