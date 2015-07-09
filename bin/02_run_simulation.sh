#! /bin/bash
# Run the simulation with the given config file

# Global constants and functions
cd $(dirname "$0")
. global.sh
cd "${OLDPWD}"


##### Script options
compile=false
foreground=false
#####


function usage() {
    message="\
Usage: $(basename $0) <config file> [options...]
Run the simulation with the given config file and logs the output

Parameters:
    <config file>
        path of the config file

Script options:
    -h, --help
        display this message
    -c, --compile
        compile the simulator
    -f, --foreground
        run the job in foreground (while still logging the output)\
"

    echo "${message}"
    exit 0
}


# First check if only the help is asked
case "$1" in
    -h|--help|help|"") usage;;
esac

# Assign the firsts arguments
pathConfig="$1"

# Verify that the config file exists and is a regular file/link
if [[ ! -f "${pathConfig}" ]] && [[ ! -L "${pathConfig}" ]]; then
    error "The given config file needs to be an existing regular file or a link: ${pathConfig}"
fi

# Parse the options
shift 1 # Remove the first argument from the array
while [[ "$#" != 0 ]] ; do
    case "$1" in
        # Script options
        -c|--compile) compile=true;;
        -f|--foreground) foreground=true;;
        -h|--help)
            usage
            ;;
        "")
            ;;
        *)
            echo "Unknown option: \"$1\", continuing execution"
            ;;
    esac

    # Switch to next argument
    shift 1
done

# Compile the simulator if asked
if [[ "${compile}" == "true" ]] ; then
    echo "----- Begin simulator compiling"
    "${script_compile}"
    echo "----- End of simulator compiling"
    echo
fi

# Add the simulator directory to the classpath
export CLASSPATH="${CLASSPATH}:${dirProject}/src"

# Add the necessary libraries to the classpath
for jar in "${dirProject}"/lib/*.jar; do
    echo "${CLASSPATH}" | grep -q "${jar}"
    [[ $? -ne 0 ]] && export CLASSPATH="${CLASSPATH}:${jar}"
done

# Change directory to the one containing the config file
cd $(dirname "${pathConfig}")

# Compute the log files paths (= config file path - .cfg + .{out,err})
fileNameConfig=$(basename "${pathConfig}")
fileNameLogout=$(basename "${pathConfig}" .cfg).out
fileNameLogerr=$(basename "${pathConfig}" .cfg).err
pathLogout=$(dirname "${pathConfig}")/"${fileNameLogout}"
pathLogerr=$(dirname "${pathConfig}")/"${fileNameLogerr}"

# Run the simulator and display the log file path
if [[ "${foreground}" == "true" ]] ; then
    echo "About to start a job, resulting log files: ${pathLogout}, ${pathLogerr}"
    echo "=========="
    { { time java peersim.Simulator "${fileNameConfig}"; } \
        > >(tee -a "${fileNameLogout}"); } \
       2> >(tee -a "${fileNameLogerr}")
else
    { time java peersim.Simulator "${fileNameConfig}"; } \
        >> "${fileNameLogout}" \
       2>> "${fileNameLogerr}" &
    echo "Started a job, resulting log files: ${pathLogout}, ${pathLogerr}"
fi

exit 0
