#! /bin/bash
# Generate all the config files needed to plot all the graphs

# Global constants and functions
cd $(dirname "$0")
. global.sh
cd "${OLDPWD}"

commonOptions="$@"

for size in 1 10 100; do
    for density in 0.5 0.1 0.01; do
    "${scriptGenCfg}" "normal"    "n_${size}k" ${commonOptions} \
        --nodes $((size*1000)) --density "${density}"
    "${scriptGenCfg}" "duplicate" "d_${size}k" ${commonOptions} \
        --nodes $((size*1000)) --density "${density}"
#    "${scriptGenCfg}" "hop"       "h"         ${commonOptions}
    done
done

exit 0
