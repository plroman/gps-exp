#! /usr/bin/env python2
# Create the csv file containing the latencies
# 1. For both input files, read them line by line checking if the values are
#    above certain thresholds and keep the lowest round for each crossing value
# 2. Print the 2D matrix of latencies (rounds) into the output csv file


from __future__ import print_function
import csv
import os
import sys


OUTPUT_BASENAME = 'latency.csv'
X = ['First node', '50% nodes', '90% nodes', '99% nodes']
Y = ['Latency', 'N nodes', 'P+S nodes', 'P nodes', 'S nodes']


def usage():
    message = """
Usage: {} <normal gossip .csv> <priority gossip .csv>
Create the csv file containing the latencies: {}

Parameters:
    <normal gossip csv>
        the merged csv from normal gossip runs
    <priority gossip csv>
        the merged csv from priority gossip runs

Script options:
    -h, --help
        display this message
""".format(os.path.basename(__file__), OUTPUT_BASENAME)

    print(message, file=sys.stderr)
    sys.exit(2)

# Read a file line by line and call treatLine on them
def parseFile(fileIndex):
    file = open(sys.argv[fileIndex], 'r')
    try:
        reader = csv.reader(file)
        for line in reader:
            # Ignore empty lines and header lines
            if len(line) == 0 or line[0] == 'round':
                continue

            # Treat the line
            treatLine(line, fileIndex)
    finally:
        file.close()

# See if the data contained in the given line is relevant
def treatLine(line, fileIndex):
    round      = line[0]
    nodesRecv  = float(line[4])
    nodesRecvP = float(line[5])
    nodesRecvS = float(line[6])

    # Normal gossip
    if fileIndex == 1:
        addToData(1, round, nodesRecv)

    # Priority gossip
    if fileIndex == 2:
        addToData(2, round, nodesRecv)
        addToData(3, round, nodesRecvP)
        addToData(4, round, nodesRecvS)

# Check if the given value is above a certain threshold and if it is the first
# round where this threshold is crossed, if so, add it to the data matrix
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

# Verify the number of arguments
if len(sys.argv) < 3:
    print('Missing at least one argument out of: normal gossip csv, priority' +
        'gossip csv', file=sys.stderr)
    sys.exit(2)

# Initialise the data structure (2D matrix that looks like the output csv)
data = []
data.append(Y)
for i in range(len(X)):
    data.append([])
    for _ in range(len(Y)):
        data[i+1].append('')
    data[i+1][0] = X[i]

# Parse both input csv files (in any order)
parseFile(1)
parseFile(2)

# Compute the output csv filename from the first input file
outputDirName = os.path.dirname(sys.argv[1])
if len(outputDirName) == 0:
    outputFileName = OUTPUT_BASENAME
else:
    outputFileName = outputDirName + '/' + OUTPUT_BASENAME

# Print the data to the output csv file
outputFile = open(OUTPUT_BASENAME, 'w')
for line in data:
    outputFile.write(','.join(line) + '\n')
outputFile.close

print('Generated ' + outputFileName)
sys.exit(0)
