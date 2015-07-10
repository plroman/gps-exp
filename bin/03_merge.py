#!/usr/bin/env python2

import csv
import sys


def printLine(line):
    print '%02.f,%f,%f,%f,%f,%f,%f,%d,%d,%d,%d,%d,%d,%f,%f,%f' % (line[0], line[1], line[2], line[3], line[4], line[5], line[6], line[7], line[8], line[9], line[10], line[11], line[12], line[13], line[14], line[15])


inputFiles = sys.argv[1:]
outputFile = 'TODO'
container = []
header = ''

# Read all the files one by one and add each line to the container
for fileName in inputFiles:
    file = open(fileName, 'rt')

    try:
        reader = csv.reader(file)
        for line in reader:
            # Ignore empty lines and header lines
            if len(line) == 0:
                continue

            if line[0] == 'round':
                header = line
                continue

            container.append(line)
    finally:
        file.close()

# Sort the container according to the first value of each line (round number)
container.sort()

print ','.join(header)

previousRound = container[0][0]
average = []
for i in range(len(container[0])):
    average.append(0.0)

for line in container:
    round = line[0]

    # New round: time to average the values of the previous round and print them
    if round != previousRound:
        # Average the values (divide by the number of input files)
        for i in range(len(line)):
            average[i] /= len(inputFiles)

        # Print the line in the csv
        printLine(average)

        # Reset the average list
        for i in range(len(average)):
            average[i] = 0

    # Add the current round to the average list
    for i in range(len(line)):
        average[i] += float(line[i])

    previousRound = round


# Average the values (divide by the number of input files)
for i in range(len(line)):
    average[i] /= len(inputFiles)

# Print the line in the csv
printLine(average)

