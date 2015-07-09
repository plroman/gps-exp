#! /bin/bash
# Generate all the config files needed to plot all the graphs

# Global constants and functions
cd $(dirname "$0")
. global.sh
cd "${OLDPWD}"

common_options="$@"

"${scriptGenCfg}" "normal"    "n" ${common_options}
"${scriptGenCfg}" "duplicate" "d" ${common_options}
"${scriptGenCfg}" "hop"       "h" ${common_options}

exit 0
