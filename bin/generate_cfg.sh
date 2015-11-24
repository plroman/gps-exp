#! /bin/bash
# Generate a config file to perform one simulation under the given parameters

##### Config options
simulationId=willBeFilled
protocol=willBeFilled
rps=willBeFilled

nodes=1000000
endTime=25
latencyMin=1
latencyMax=1
step=1
stepRps=10

density=0.1
fanout=10
rpsViewSize=50
sources=10
variables=10
delayUpdates=1
alpha=0
beta=0
useTags=true
dupSendP=1
dupSendS=2
hopThreshold1=willBeFilled
hopThreshold2=willBeFilled
#####


function usage() {
    message="\
Usage: $(basename $0) <directory> <protocol> <simulation id> [options...]
Generate a config file to perform one simulation under the given parameters

Parameters:
    <directory>
        directory to put the generated cfg in
    <protocol>
        possible values: s|simple, d|dup|duplicate, h|hop
    <simulation id>
        unique id to differentiate the simulations results (1 <= length <= 53)

Script options:
    -h, --help
        display this message

Simulation options:
    --nodes INTEGER
        number of nodes in the network
        default: 1000000
    --endTime INTEGER
        maximum number of rounds allowed before the simulation stops
        default: 25
    --latencyMin INTEGER
    --latencyMax INTEGER
        latency for a message to reach another nodes
        for each message, the latency is uniformly taken between min and max
        default: latencyMin = 1
                 latencyMax = 1
    --step INTEGER
        number of rounds between two activations of each control class
        default: 1
    --stepRps INTEGER
        number of rounds between two activations of the Random Peer Sampler
        default: 10
    --fanout INTEGER
        number of nodes to send messages to at each retransmission
        default: 10
    --rpsViewSize INTEGER
        number of nodes to store in the view of the Random Peer Sampling
        default: 50
    --density FLOAT
        ratio of primary nodes (ex: 0.1 = 10% of primary nodes)
        default: 0.1
    --sources INTEGER
        number of nodes that send an initial message
        default: 10
    --variables INTEGER
        number of replicated variables
        default: 10
    --delayUpdates INTEGER
        delay between each update
        default: 1
    --alpha INTEGER
        number of S nodes included in the P neighbourhoods (diversity mechanism)
        default: 0
    --beta INTEGER
        number of P nodes included in the S neighbourhoods (diversity mechanism)
        default: 0
    --notags
        in pgossipdup, desactivate the tags
    --dupSendP INTEGER
    --dupSendS INTEGER
        in pgossipdup, send to P when received dupSendP identical messages
                        and to S when received dupSendS identical messages
        default: dupSendP = 1
                 dupSendS = 2
    --hopThreshold1 INTEGER
    --hopThreshold2 INTEGER
        in pgossiphop, X < hopThreshold1 < Y < hopThreshold2 < Z
        when a message hop equals X, the message is gossiped to P nodes
                                  Y,                            P nodes and S nodes
                                  Z,                            S nodes
        default: hopThreshold1 = ceil(log(nodes * density) / log(fanout))
                 hopThreshold2 = hopThreshold1 + 1\
"

    echo "${message}" >&2
    exit 2
}

# Display the error message and exits the script
function error() {
    [[ -n "$1" ]] && echo "$1" >&2
    exit 2
}


# First check if only the help is asked
case "$1" in
    -h|--help|help|"") usage;;
esac

# Verify the number of arguments
if [[ $# -lt 3 ]]; then
    error "Missing at least one argument out of: directory, protocol, simulation id"
fi

# Assign the firsts arguments
pathDir="$1"
protocol="$2"
simulationId="$3"

# Create the directory if it does not exist
if [[ ! -d "${pathDir}" ]]; then
    mkdir -p "${pathDir}" || error "Could not create ${pathDir}"
fi

# Verify the protocol value and rename it to fill the peersim cfg file
case "${protocol}" in
    s|simple)        protocol="sgossip";;
    d|dup|duplicate) protocol="pgossipdup";;
    h|hop)           protocol="pgossiphop";;
    *) error "The given protocol has an unexpected value: ${protocol}";;
esac

# Verify the simulation id value (non empty string and 53 characters max)
simulationIdMaxLength=64
if [[ -n "${simulationId}" ]] && [[ "${#simulationId}" -gt "${simulationIdMaxLength}" ]]; then
    error "The given simulation id needs to be between 1 and ${simulationIdMaxLength} characters long"
fi

# Parse the options
shift 3 # Remove the first arguments from the array
while [[ $# != 0 ]] ; do
    case "$1" in
        # Simulation options
        --nodes)         nodes="$2";         shift 1;;
        --endTime)       endTime="$2";       shift 1;;
        --latencyMin)    latencyMin="$2";    shift 1;;
        --latencyMax)    latencyMax="$2";    shift 1;;
        --step)          step="$2";          shift 1;;
        --stepRps)       stepRps="$2";       shift 1;;
        --fanout)        fanout="$2";        shift 1;;
        --rpsViewSize)   rpsViewSize="$2";   shift 1;;
        --density)       density="$2";       shift 1;;
        --sources)       sources="$2";       shift 1;;
        --variables)     variables="$2";     shift 1;;
        --delayUpdates)  delayUpdates="$2";  shift 1;;
        --alpha)         alpha="$2";         shift 1;;
        --beta)          beta="$2";          shift 1;;
        --notags)        useTags=false;             ;;
        --dupSendP)      dupSendP="$2";      shift 1;;
        --dupSendS)      dupSendS="$2";      shift 1;;
        --hopThreshold1) hopThreshold1="$2"; shift 1;;
        --hopThreshold2) hopThreshold2="$2"; shift 1;;

        # Script options
        -h|--help)
            usage
            ;;
        "")
            ;;
        *)
            error "Unknown option: \"$1\""
            ;;
    esac

    # Switch to the next argument
    shift 1
done

# Knowing which protocol is used, we determine the RPS to use
case "${protocol}" in
    sgossip)               rps="srps";;
    pgossipdup|pgossiphop) rps="prps";;
esac

# Set the default hop thresholds
# hopThreshold1 = ceil(log(nodes * density) / log(fanout))
# hopThreshold2 = hopThreshold1 + 1
if [[ "${hopThreshold1}" == "willBeFilled" ]]; then
    hopThreshold1=$(awk -v OFMT="%.0f" \
        "function ceil(x) {return (x % 1) ? int(x) + 1 : x}
        BEGIN{ \
        out = log(${nodes} * ${density}) / log(${fanout}); \
        print ceil(out)}")
fi

if [[ "${hopThreshold2}" == "willBeFilled" ]]; then
    hopThreshold2=$((hopThreshold1+1))
fi

# Add 1 round to the simulation time because the stats are produced at the
# beginning of each round and not at the end (see java code)
endTime=$((endTime+1))

# Generate the config file path and verify that it doesn't exist
pathConfig="${pathDir}/${simulationId}.cfg"
if [[ -e "${pathConfig}" ]]; then
    error "The given simulation id has already been used, file \"${pathConfig}\" already exists"
fi

# Create the config file
touch "${pathConfig}"

# Add the common chunk of the file
cat >> "${pathConfig}" <<EOF
#######################################
# Common to simple and priority gossip
#######################################
include.control                     ${rps} stats

simulation.endtime                  ${endTime}
network.size                        ${nodes}

init.sch                            CDScheduler
init.sch.protocol                   ${protocol}
#init.sch.randstart

init.src                            SourceSetter
init.src.protocol                   ${protocol}
init.src.sources                    ${sources}
init.src.variables                  ${variables}
init.src.delay                      ${delayUpdates}

control.stats                       RoundStats
control.stats.step                  ${step}
control.stats.protocol              ${protocol}
control.stats.density               ${density}
control.stats.sources               ${sources}

protocol.transport                  UniformRandomTransport
protocol.transport.mindelay         ${latencyMin}
protocol.transport.maxdelay         ${latencyMax}

protocol.neighboursP                NeighboursLinkable
protocol.neighboursS                NeighboursLinkable
protocol.neighboursPS               NeighboursLinkable

EOF

# Add the chunk specific to simple gossip
if [[ "${protocol}" == "sgossip" ]]; then
    cat >> "${pathConfig}" <<EOF
################
# Simple gossip
################
control.srps                        SimpleRandomPeerSampler
control.srps.step                   ${stepRps}
control.srps.viewSize               ${rpsViewSize}
control.srps.linkableP              neighboursP

protocol.sgossip                    SimpleGossip
protocol.sgossip.step               ${step}
protocol.sgossip.linkableP          neighboursP
protocol.sgossip.transport          transport
protocol.sgossip.fanout             ${fanout}
protocol.sgossip.variables          ${variables}

EOF
fi

# Add the chunk common to both priority gossips
if [[ "${protocol}" == "pgossipdup" ]] || [[ "${protocol}" == "pgossiphop" ]]; then
    cat >> "${pathConfig}" <<EOF
##################
# Priority gossip
##################
init.prim                           PrimarySetter
init.prim.protocol                  ${protocol}
init.prim.density                   ${density}

control.prps                        PriorityRandomPeerSampler
control.prps.step                   ${stepRps}
control.prps.viewSize               ${rpsViewSize}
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
    cat >> "${pathConfig}" <<EOF
protocol.pgossipdup                 PriorityGossipDuplicate
protocol.pgossipdup.step            ${step}
protocol.pgossipdup.linkableP       neighboursP
protocol.pgossipdup.linkableS       neighboursS
protocol.pgossipdup.transport       transport
protocol.pgossipdup.fanout          ${fanout}
protocol.pgossipdup.tagsActivated   ${useTags}
protocol.pgossipdup.dupSendP        ${dupSendP}
protocol.pgossipdup.dupSendS        ${dupSendS}
protocol.pgossipdup.variables       ${variables}

EOF
fi

# Add the chunk specific to priority gossip using hops
if [[ "${protocol}" == "pgossiphop" ]]; then
    cat >> "${pathConfig}" <<EOF
protocol.pgossiphop                 PriorityGossipHop
protocol.pgossiphop.step            ${step}
protocol.pgossiphop.linkableP       neighboursP
protocol.pgossiphop.linkableS       neighboursS
protocol.pgossiphop.linkablePS      neighboursPS
protocol.pgossiphop.transport       transport
protocol.pgossiphop.fanout          ${fanout}
protocol.pgossiphop.hopThreshold1   ${hopThreshold1}
protocol.pgossiphop.hopThreshold2   ${hopThreshold2}
protocol.pgossiphop.variables       ${variables}

EOF
fi

echo "Generated config file: ${pathConfig}"

exit 0
