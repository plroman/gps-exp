#! /bin/bash
# Generate all the config files needed to plot all the graphs and run them all

function usage() {
    message="\
Usage: $(basename $0) <directory> [options...]
Generate all the config files needed to plot all the graphs and run them all

Parameters:
    <directory>
        path to the directory that will contain the results (created if needed)

Script options:
    -h, --help
        display this message

    All the options from the script that generates config files
    All the given options are applied to all the generated config files
"

    echo "${message}" >&2
    exit 2
}

# Display the error message, a generic message and exits the script
function error() {
    [[ -n "$1" ]] && echo "$1" >&2
    exit 2
}


# First check if only the help is asked
case "$1" in
    -h|--help|help|"") usage;;
esac

# Verify the number of arguments
if [[ $# -lt 1 ]]; then
    error "Missing at least one argument out of: directory"
fi

# Find the absolute path of the script that generates cfg
cd "$(dirname $0)"
scriptGenerateCfg="${PWD}/generate_cfg.sh"
cd "${OLDPWD}"

# Assign the firsts arguments
pathDir="$1"
shift
commonOptions="$@"

# Generate all the cfg
for size in 1000; do
    "${scriptGenerateCfg}" "${pathDir}" "simple"    "s_${size}k" ${commonOptions} \
        --nodes $((size*1000))

    for density in 0.5 0.1 0.01; do
    "${scriptGenerateCfg}" "${pathDir}" "duplicate" "d_${size}k_${density}d" ${commonOptions} \
        --nodes $((size*1000)) --density "${density}"
    "${scriptGenerateCfg}" "${pathDir}" "hop"       "h_${size}k_${density}d" ${commonOptions} \
        --nodes $((size*1000)) --density "${density}"
    done
done
