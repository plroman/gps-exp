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

# For every config file, merge the outputs and create the latency csv
for cfg in "${pathDir}"/*.cfg; do
    simulationId=$(basename "${cfg}" .cfg)
    "${scriptMerge}" "${pathDir}/${simulationId}".out.*
    "${scriptLatencies}" "${pathDir}/${simulationId}.rounds.csv"
done

# Create all the plots
"${scriptPlots}" "${pathDir}"

# Clean the directory by only letting the pdfs in it, move the rest to subdirs
# Output of the runs (*.out.*, *.err.*) -> trash
# Everything else but the .pdf (.cfg, .csv, .plot) -> data
pathData="${pathDir}/data"
pathTrash="${pathDir}/trash"
mkdir -p "${pathData}"   || error "Could not create ${pathData}"
mkdir -p "${pathTrash}"  || error "Could not create ${pathTrash}"

mv "${pathDir}"/*.{cfg,csv,plot} "${pathData}"/
mv "${pathDir}"/*.{out,err}.*    "${pathTrash}"/

echo "=="
echo "${pathData} contains *.cfg, *.csv, *.plot"
echo "${pathTrash} contains *.out.*, *.err.*"
