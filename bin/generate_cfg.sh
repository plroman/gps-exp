#! /bin/bash
# Generate a config file to perform one simulation under the given parameters

# TODO: default threshold could be the 1 + log(density*size)
# TODO: think about default values in general
# TODO: add the default value in usage?

# Global constants and functions
cd $(dirname "$0")
. global.sh
cd "${OLDPWD}"

##### Config options
simulationId=will_be_filled
protocol=will_be_filled
rps=will_be_filled

nodes=1000
msg=$((nodes*100))
endTime=20
latency=1
step=1
stepRps=$((step*10))

alpha=0
beta=${alpha}
density=0.1
fanout=10
hopThreshold1=2
hopThreshold2=5
useTags=false
#####


function usage() {
    message="\
Usage: $(basename $0) <protocol> <simulation id> [options...]
Generate a config file to perform one simulation under the given parameters

Parameters:
    <protocol>
        possible values: normal, dup (duplicate), hop
    <simulation id>
        unique id to differentiate the simulations results (1 <= length <= 53)

Script options:
    -h, --help
        display this message

Simulation options:
    --nodes INTEGER
        number of nodes in the network
    --msg INTEGER
        maximum number of messages allowed before the simulation stops
    --endTime INTEGER
        maximum number of rounds allowed before the simulation stops
    --latency INTEGER
        latency between two nodes
    --step INTEGER
        number of rounds between two activations of each control class
    --stepRps INTEGER
        number of rounds between two activations of the Random Peer Sampler
    --alpha INTEGER
        number of S nodes included in the P neighbourhoods (diversity mechanism)
    --beta INTEGER
        number of P nodes included in the S neighbourhoods (diversity mechanism)
    --density FLOAT
        ratio of primary nodes (0.1 = 10% of P nodes)
    --fanout INTEGER
        number of nodes receiving a message at each retransmission
    --hopThreshold1 INTEGER
    --hopThreshold2 INTEGER
        X < threshold1 < Y < threshold2 < Z
        when a message hop equals X, the message is gossiped to P nodes
                                  Y,                            P nodes and S nodes
                                  Z,                            S nodes
    --tags
        activate the tags when using priority gossip with duplicates
"

    echo "${message}"
    exit 0
}


# First check if only the help is asked
case "$1" in
    -h|--help|help|"") usage;;
esac

# Verify the number of arguments
if [[ $# -lt 2 ]]; then
    error "Missing at least one argument out of: protocol, simulation id"
fi

# Assign the firsts arguments
protocol="$1"
simulationId="$2"

# Verify the protocol value
case "${protocol}" in
    n|normal);;
    d|dup|duplicate);;
    h|hop);;
    *) error "The given protocol has an unexpected value: ${protocol}";;
esac

# Verify the simulation id value (non empty string and 53 characters max)
simulationIdMaxLength=$((64-1-${#date}))
if [[ -n "${simulationId}" ]] && [[ "${#simulationId}" -gt "${simulationIdMaxLength}" ]]; then
    error "The given simulation id needs to be between 1 and ${simulationIdMaxLength} characters long"
fi

# Parse the options
shift 2 # Remove the first arguments from the array
while [[ $# != 0 ]] ; do
    case "$1" in
        # Simulation options
        --nodes)         nodes="$2";         shift 1;;
        --msg)           msg="$2";           shift 1;;
        --endTime)       endTime="$2";       shift 1;;
        --latency)       latency="$2";       shift 1;;
        --step)          step="$2";          shift 1;;
        --stepRps)       stepRps="$2";       shift 1;;
        --alpha)         alpha="$2";         shift 1;;
        --beta)          beta="$2";          shift 1;;
        --density)       density="$2";       shift 1;;
        --fanout)        fanout="$2";        shift 1;;
        --hopThreshold1) hopThreshold1="$2"; shift 1;;
        --hopThreshold2) hopThreshold2="$2"; shift 1;;
        --tags)          useTags=true;              ;;

        # Script options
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

# Rename the protocol to fill the peersim cfg file
case "${protocol}" in
    n|normal)        protocol="ngossip";;
    d|dup|duplicate) protocol="pgossipdup";;
    h|hop)           protocol="pgossiphop";;
esac

# Knowing which protocol is used, we determine the RPS to use
case "${protocol}" in
    ngossip)               rps="nrps";;
    pgossipdup|pgossiphop) rps="prps";;
esac

# Generate the config file path and verify that it doesn't exist
pathAbsoluteConfig="${dirResults}/${simulationId}.cfg"
pathRelativeConfig=$(realpath --relative-to=. "${pathAbsoluteConfig}")
if [[ -e "${pathRelativeConfig}" ]]; then
    error "The given simulation id has already been used, file \"${pathRelativeConfig}\" already exists"
fi

# Create the config file
touch "${pathRelativeConfig}"

# Add the common chunk of the file
cat >> "${pathRelativeConfig}" <<EOF
#######################################
# Common to normal and priority gossip
#######################################
include.control                     ${rps} msg diss

#random.seed                         1234567890
simulation.endtime                  ${endTime}
network.size                        ${nodes}

init.sch                            CDScheduler
init.sch.protocol                   ${protocol}
#init.sch.randstart

control.msg                         MessageCounter
control.msg.step                    ${step}
control.msg.protocolId              transport
control.msg.maxMsg                  ${msg}

control.diss                        DisseminationControl
control.diss.step                   ${step}
control.diss.protocolId             ${protocol}

protocol.transport                  ReliableTransport
protocol.transport.latency          ${latency}

protocol.neighboursP                NeighboursLinkable
protocol.neighboursS                NeighboursLinkable
protocol.neighboursPS               NeighboursLinkable

EOF

# Add the chunk specific to normal gossip
if [[ "${protocol}" == "ngossip" ]]; then
    cat >> "${pathRelativeConfig}" <<EOF
################
# Normal gossip
################
control.nrps                        NormalRandomPeerSampler
control.nrps.step                   ${stepRps}
control.nrps.degree                 ${fanout}
control.nrps.linkableP              neighboursP

protocol.ngossip                    NormalGossip
protocol.ngossip.step               ${step}
protocol.ngossip.linkableP          neighboursP
protocol.ngossip.transport          transport

EOF
fi

# Add the chunk common to both priority gossips
if [[ "${protocol}" == "pgossipdup" ]] || [[ "${protocol}" == "pgossiphop" ]]; then
    cat >> "${pathRelativeConfig}" <<EOF
##################
# Priority gossip
##################
init.prim                           PrimarySetter
init.prim.protocolId                ${protocol}
init.prim.density                   ${density}

control.prps                        PriorityRandomPeerSampler
control.prps.step                   ${stepRps}
control.prps.degree                 ${fanout}
control.prps.protocol               ${protocol}
control.prps.linkableP              neighboursP
control.prps.linkableS              neighboursS
control.prps.linkablePS             neighboursPS
control.prps.alpha                  ${alpha}
control.prps.beta                   ${beta}

EOF
fi

# Add the chunk specific to priority gossip using duplicates
if [[ "${protocol}" == "pgossipdup" ]]; then
    cat >> "${pathRelativeConfig}" <<EOF
protocol.pgossipdup                 PriorityGossipDuplicate
protocol.pgossipdup.step            ${step}
protocol.pgossipdup.linkableP       neighboursP
protocol.pgossipdup.linkableS       neighboursS
protocol.pgossipdup.transport       transport
protocol.pgossipdup.tagsActivated   ${useTags}

EOF
fi

# Add the chunk specific to priority gossip using hops
if [[ "${protocol}" == "pgossiphop" ]]; then
    cat >> "${pathRelativeConfig}" <<EOF
protocol.pgossiphop                 PriorityGossipHop
protocol.pgossiphop.step            ${step}
protocol.pgossiphop.linkableP       neighboursP
protocol.pgossiphop.linkableS       neighboursS
protocol.pgossiphop.linkablePS      neighboursPS
protocol.pgossiphop.transport       transport
protocol.pgossiphop.hopThreshold1   ${hopThreshold1}
protocol.pgossiphop.hopThreshold2   ${hopThreshold2}

EOF
fi

echo "Generated config file: ${pathRelativeConfig}"

exit 0
