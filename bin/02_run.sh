#! /bin/bash
# Run the simulation X times with the given config file and logs the outputs

# Global constants and functions
cd $(dirname "$0")
. global.sh
cd "${OLDPWD}"


##### Script options
compile=false
foreground=false
runs=25
start=1
#####


function usage() {
    message="\
Usage: $(basename $0) <config file> [options...]
Run the simulation X times with the given config file and logs the outputs

Parameters:
    <config file>
        path of the config file

Script options:
    -h, --help
        display this message
    -c, --compile
        compile the simulator
        default: false
    -f, --foreground
        run the job in foreground (while still logging the output)
        default: false
    --runs INTEGER
        number of times the simulator has to be run
        default: 25
    --start INTEGER
        identifier of the first run, can be useful if launching runs in
        several steps (not all at once)\
        default: 1
"

    echo "${message}" >&2
    exit 2
}


# First check if only the help is asked
case "$1" in
    -h|--help|help|"") usage;;
esac

# Verify the number of arguments
if [[ $# -lt 1 ]]; then
    error "Missing at least one argument out of: config file"
fi

# Assign the firsts arguments
pathConfig="$1"

# Verify that the config file exists
if [[ ! -f "${pathConfig}" ]]; then
    error "The given config file needs to be an existing regular file or a link: ${pathConfig}"
fi

# Parse the options
shift 1 # Remove the first argument from the array
while [[ "$#" != 0 ]] ; do
    case "$1" in
        # Script options
        --runs)          runs="$2";        shift 1;;
        --start)         start="$2";       shift 1;;
        -c|--compile)    compile=true             ;;
        -f|--foreground) foreground=true          ;;
        -h|--help)
            usage
            ;;
        "")
            ;;
        *)
            error "Unknown option: \"$1\""
            ;;
    esac

    # Switch to next argument
    shift 1
done

# Compile the simulator if asked
if [[ "${compile}" == "true" ]] ; then
    "${scriptCompile}"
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
fileNameLogRoot=$(basename "${pathConfig}" .cfg)
pathLogRoot=$(dirname "${pathConfig}")/"${fileNameLogRoot}"

# Compute the last run identifier
end=$((start+runs-1))

# Run the simulator and display the log file path
if [[ "${foreground}" == "true" ]] ; then
    echo "Starting job(s), resulting log files: ${pathLogRoot}.out.*, ${pathLogRoot}.err.*"
    echo "=========="

    for run in $(seq -f '%03.f' ${start} "${end}"); do
        { { time java peersim.Simulator "${fileNameConfig}"; } \
             > >(tee -a "${fileNameLogRoot}.out.${run}"); } \
            2> >(tee -a "${fileNameLogRoot}.err.${run}")
    done
else
    echo "Starting job(s), resulting log files: ${pathLogRoot}.out.*, ${pathLogRoot}.err.*"
    echo "tail -f ${pathLogRoot}.err.*"
    for run in $(seq -f '%03.f' ${start} "${end}"); do
        { time java peersim.Simulator "${fileNameConfig}"; } \
             >> "${fileNameLogRoot}.out.${run}" \
            2>> "${fileNameLogRoot}.err.${run}" &
    done
fi

exit 0
