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

# Switch to the directory containing the config file
cd "$(dirname $1)"
cfgFile="$(basename $1)"

# Add the simulator directory to the classpath
export CLASSPATH="${CLASSPATH}:${dirProject}/src"

# Add the necessary libraries to the classpath
for jar in "${dirProject}"/lib/*.jar; do
    echo "${CLASSPATH}" | grep -q "${jar}"
    [[ $? -ne 0 ]] && export CLASSPATH="${CLASSPATH}:${jar}"
done

# Heapsize of 20G max and GC single threaded so that a run takes only 1 thread
jvm="-d64 -Xms1G -Xmx20G -XX:+UseSerialGC"

#prof="-Xprof"
#prof="-agentlib:hprof=file=cpu.txt,cpu=samples,depth=200,interval=10"
#prof="-agentlib:hprof=file=heap.txt,heap=sites,depth=200"

time java ${prof} ${jvm} peersim.Simulator "${cfgFile}"
