#! /usr/bin/env python2
# Create the csv file containing the latencies
# 1. Read the input file line by line checking if the values are above certain
#    thresholds and keep the lowest round for each value crossing a threshold
# 2. Print the 2D matrix of latencies (rounds) into the output csv file
#    Print one column for normal gossip and three for priority (P+S, P, S)

from __future__ import print_function
import csv
import os
import re
import sys

# Horizontal and vertical headers of the generated csv file
X          = ['First node', '50% nodes', '90% nodes', '99% nodes']
Y_NORMAL   = ['Latency', 'Norm']
Y_PRIORITY = ['Latency', 'P+S', 'P', 'S']


def usage():
    message = """
Usage: {} <simulationId.rounds.csv>
Create the csv file containing the latencies for the given simulationId

Parameters:
    <simulationId.rounds.csv>
        the merged csv from several gossip runs
Script options:
    -h, --help
        display this message
""".format(os.path.basename(__file__))

    print(message, file=sys.stderr)
    sys.exit(2)

# Read a file line by line and call treatLine on them
def parseFile(fileName):
    init = True
    file = open(fileName, 'r')
    try:
        reader = csv.reader(file)
        for line in reader:
            # Ignore empty lines and header lines
            if len(line) == 0 or line[0] == 'round':
                continue

            # Treat the line
            treatLine(line, init)
            init = False
    finally:
        file.close()

# See if the data contained in the given line is relevant
def treatLine(line, init):
    round      = line[0]
    nodesS     = float(line[3])
    nodesRecv  = float(line[7])
    nodesRecvP = float(line[8])
    nodesRecvS = float(line[9])

    if nodesS == 0:
        # Normal gossip
        createExtraColumns(init, False)
        addToData(1, round, nodesRecv)
    else:
        # Priority gossip
        createExtraColumns(init, True)
        addToData(1, round, nodesRecv)
        addToData(2, round, nodesRecvP)
        addToData(3, round, nodesRecvS)

# Add the extra columns to the data matrix, not the same number of columns
# if it's a normal gossip or a priority gossip
def createExtraColumns(init, isPriorityGossip):
    if not init:
        return

    Y = None
    if isPriorityGossip:
        Y = Y_PRIORITY
    else:
        Y = Y_NORMAL

    # Add the header
    data[0] = Y

    # Create a new column for each line (take into account the already
    # created first line and first column)
    for i in range(len(X)):
        for _ in range(len(Y)-1):
            data[i+1].append('')

# Check if the given value is above a certain threshold and if it is the first
# round where this threshold is crossed, add it to the data matrix
def addToData(column, round, value):
    if  data[1][column] == '' and value >   0:
        data[1][column] = round
    if  data[2][column] == '' and value >= 50:
        data[2][column] = round
    if  data[3][column] == '' and value >= 90:
        data[3][column] = round
    if  data[4][column] == '' and value >= 99:
        data[4][column] = round


# First check if only the help is asked
if len(sys.argv) == 1 or sys.argv[1] in ["-h", "--help", "help"]:
    usage()

# Initialise the data structure (2D matrix that looks like the output csv)
data = []
data.append([])
for i in range(len(X)):
    data.append([])
    data[i+1].append(X[i])

# Parse the input csv file and fill the data matrix
parseFile(sys.argv[1])

# Compute the output csv filename from the first input file
# (simulationId.rounds.csv-> simulationId.latencies.csv)
outputFileName = re.sub('\.rounds\.csv', '.latencies.csv', sys.argv[1])

# Print the data to the output csv file
outputFile = open(outputFileName, 'w')
for line in data:
    outputFile.write(','.join(line) + '\n')
outputFile.close

print('Generated ' + outputFileName)
sys.exit(0)
