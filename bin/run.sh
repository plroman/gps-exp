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

# Heapsize of 8G and GC on a single thread so that a run takes only 1 thread
jvmOptions="-Xms8G -Xmx8G -XX:+UseSerialGC"

time java ${jvmOptions} peersim.Simulator "$1"
