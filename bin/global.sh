#! /bin/bash
# Contains global variables/constants for other scripts to use

# Display the error message, a generic message and exits the script
function error() {
    generic="Use the --help option to display the usage of this script"
    [[ -n "$1" ]] && echo "$1" >&2
    echo -e "${generic}" >&2
    echo "Aborting execution" >&2
    exit 2
}

# If realpath doesn't exist, redefine a simple version of it that gives the
# absolute path of the last given argument
function realpath() {
    local bin="/usr/bin/realpath"
    local dir="${@: -1}"

    type "${bin}" &> /dev/null
    if [[ $? -eq 0 ]]; then
        # Use the existing one
        "${bin}" "$@"
    else
        # Redefine it (don't handle options)
        if [[ "${dir}" =~ ^\/ ]]; then
            echo "${dir}" # Use the last argument
        else
            echo "$PWD/${dir}"
        fi
    fi
}

# Path to the different directories
dirProject=$(realpath "..")
dirBin="${dirProject}/bin"
dirLib="${dirProject}/lib"
dirResults="${dirProject}/results"
dirSrc="${dirProject}/src"

# Scripts
scriptCompile="${dirBin}/compile.sh"
scriptGenerateCfg="${dirBin}/01_generate_cfg.sh"
scriptRun="${dirBin}/02_run.sh"
scriptMerge="${dirBin}/03_merge.py"
scriptLatencies="${dirBin}/04_latencies.py"
scriptPlots="${dirBin}/05_plots.rb"

# Get the date of the day in the format "1970-12-31"
date=$(date +%F)
