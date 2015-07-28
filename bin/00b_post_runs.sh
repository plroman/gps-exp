#! /bin/bash
# Once the runs are over, makes everything necessary to produce the plots

# Global constants and functions
cd $(dirname "$0")
. global.sh
cd "${OLDPWD}"


function usage() {
    message="\
Usage: $(basename $0) <directory> [options...]
Run all the post-runs scripts to generate the plots

Parameters:
    <directory>
        directory containing the results

Script options:
    -h, --help
        display this message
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
    error "Missing at least one argument out of: directory"
fi

# Assign the firsts arguments
pathDir="$1"

# Verify that the directory exists
if [[ ! -d "${pathDir}" ]]; then
    error "The given directory needs to be an existing directory: ${pathDir}"
fi

# For every config file, merge the outputs, create the latency csv and move
# every output of the runs (.out.* and .err.*) to the trash
pathTrash="${pathDir}/trash"
mkdir -p "${pathTrash}"  || error "Could not create ${pathTrash}"
for cfg in "${pathDir}"/*.cfg; do
    simulationId=$(basename "${cfg}" .cfg)
    "${scriptMerge}" "${pathDir}/${simulationId}".out.*
    mv "${pathDir}/${simulationId}".out.* "${pathDir}/${simulationId}".err.* "${pathTrash}/"
    "${scriptLatencies}" "${pathDir}/${simulationId}.rounds.csv"
done

echo "Created a trash in ${pathTrash} containing all .out.* and .err.*"

# Create all the plots
"${scriptPlots}" "${pathDir}"
