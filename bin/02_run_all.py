#! /usr/bin/env python3
# Launch all the simulations in a pool

import argparse
import os
import re
import subprocess

from multiprocessing import cpu_count, Pool, RawValue


# Read the arguments from the command line, use default value if none given
def initArgParser():
    description = "launch all the simulations in a pool"
    parser = argparse.ArgumentParser(description = description)
    parser.add_argument(
        "cfgs",
        help    = "list of config files to execute in the pool",
        nargs   = "+",
        )
    parser.add_argument(
        "--compile",
        help    = "compile the simulator (default: false)",
        action  = "store_true",
        default = False,
        )
    parser.add_argument(
        "--cores",
        help    = "number of cores to use (default: all cores)",
        type    = int,
        metavar = "INT",
        default = cpu_count(),
        )
    parser.add_argument(
        "--runs",
        help    = "launch the simulator \"runs\" times (default: 25)",
        type    = int,
        metavar = "INT",
        default = 25,
        )
    parser.add_argument(
        "--first",
        help    = "identifier of the first run (default: 1)",
        type    = int,
        metavar = "INT",
        default = 1,
        )
    return parser.parse_args()

# Run a command in a subprocess and redirect the output to the log files
def runCommand(command, logOut = None, logErr = None):
    logOutFile = None
    logErrFile = None
    try:
        if logOut != None:
            logOutFile = open(logOut, mode = "a")
        if logErr != None:
            logErrFile = open(logErr, mode = "a")

        res = subprocess.call(command, stdout = logOutFile, stderr = logErrFile)
        if res != 0:
            raise Exception("command {} returned result {}".format(command, res))

    finally:
        logOutFile.close()
        logErrFile.close()

# Launch the run script with the given cfg and logfiles
def runPeersim(cfg, logOut, logErr):
    cmd = [dirBin + "/run.sh", cfg]
    runCommand(cmd, logOut, logErr)


# Read the arguments from the command line
args = initArgParser()

# Check if all the given files exist and have the good name format (*.cfg)
for cfg in args.cfgs:
    if not os.path.isfile(cfg):
        raise Exception("File doesn't exist: " + cfg)
    if not re.match('^.*\.cfg$', cfg):
        raise Exception("File doesn't end by \'.cfg\': " + cfg)

# Get the absolute path of the bin directory
dirBin = os.path.abspath(os.path.dirname(__file__))

# Compile the simulator if asked
if args.compile:
    runCommand(dirBin + "/compile.sh")
    print("Compilation done")

# Create one tuple for each run to give to runPeersim()
allRunsParams = []
for cfg in args.cfgs:
    for i in range(args.first, args.first+args.runs):
        logOut = re.sub('.cfg$', '.out.{:03}'.format(i), cfg)
        logErr = re.sub('.cfg$', '.err.{:03}'.format(i), cfg)
        allRunsParams.append((cfg, logOut, logErr))

# Create the pool with the asked number of cores, start it and close it
poule = Pool(args.cores)
poule.starmap_async(runPeersim, allRunsParams)
poule.close()
poule.join()

print("Pool execution done")
