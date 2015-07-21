#! /usr/bin/env python2
# Merge input csv files into one averaged csv file
# 1. Put all the input lines into one big list, and have it sorted by round
# 2. Iterate over the list to average the rounds one by one
# 3. Once the same round from all the input files is averaged, format it for output
# 4. Print all the averaged rounds at once


from __future__ import print_function
import csv
import os
import re
import sys


def usage():
    message = """
Usage: {} <csv from simulation runs>+
Merge input csv files into one averaged csv file

Parameters:
    <csv from simulation runs>+
        a list of csv files to merge (ex: simulationId.out.*)

Script options:
    -h, --help
        display this message
""".format(os.path.basename(__file__))

    print(message, file=sys.stderr)
    sys.exit(2)

def averageAndOutput(inputLine, average):
    line = ''
    # Average the values (divide by the number of input files)
    for i in range(len(inputLine)):
        average[i] /= len(inputFileNames)

    # Create the csv line
    line += '{:02.0f}'.format(average[0])
    for value in average[1:]:
        line += ',{:f}'.format(value)

    # Add it to the list that will be printed later
    outputList.append(line)


# First check if only the help is asked
if len(sys.argv) == 1 or sys.argv[1] in ["-h", "--help", "help"]:
    usage()

inputFileNames = sys.argv[1:]
outputList = []
container = []
header = ''

# Read all the files one by one and add each line to the container
for fileName in inputFileNames:
    file = open(fileName, 'r')
    try:
        reader = csv.reader(file)
        for line in reader:
            # Ignore empty lines
            if len(line) == 0:
                continue
            # Save the header for the merged output csv
            if line[0] == 'round':
                header = line
                continue
            # Add the line to the container
            container.append(line)
    finally:
        file.close()

# Sort the container according to the first value of each line (the round)
container.sort()

# Add the header to the output list
outputList.append(','.join(header))

# Prepare the average list for the loop
previousRound = container[0][0]
average = []
for i in range(len(container[0])):
    average.append(0.0)

# Average the container and add to the output
for line in container:
    round = line[0]

    # New round: time to average the values of the previous round
    if round != previousRound:
        # Average the values and add it to the csv
        averageAndOutput(line, average)

        # Reset the average list
        for i in range(len(average)):
            average[i] = 0

    # Add the current round to the average list
    for i in range(len(line)):
        average[i] += float(line[i])

    previousRound = round

# Average the values of the last round and add it to the csv
averageAndOutput(line, average)

# Compute the output csv filename from the first input file
# (simuId.out.X -> simuId.rounds.csv)
outputFileName = re.sub('\.out\.[0-9]+', '.rounds.csv', inputFileNames[0])

# Print the list to the csv file
outputFile = open(outputFileName, 'w')
for line in outputList:
    outputFile.write(line + '\n')
outputFile.close

print('Generated ' + outputFileName)
sys.exit(0)
