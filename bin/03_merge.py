#! /usr/bin/env python2
# Merge input csv files into one averaged csv file and create the csv file
# for the latencies bar plot

from __future__ import print_function
import os
import re
import sys

import numpy as np
import pandas as pd


# Index list for the dataframe
INDEX_LIST = ["First node", "50% nodes", "90% nodes", "99% nodes"]


def usage():
    message = """
Usage: {} <csv from simulation runs>+
Merge input csv files into one averaged csv file and create the csv file
for the latencies bar plot

Parameters:
    <csv from simulation runs>+
        a list of csv files to merge (ex: simulationId.out.*)

Script options:
    -h, --help
        display this message
""".format(os.path.basename(__file__))

    print(message, file = sys.stderr)
    sys.exit(2)

# Return a dataframe with the latencies for one column of the csv
def dataFrameWithLowestRounds(columnInput, columnOutput):
    out = []
    checkEmptyDataFrame(out, dfAgg[dfAgg[columnInput] >   0])
    checkEmptyDataFrame(out, dfAgg[dfAgg[columnInput] >= 50])
    checkEmptyDataFrame(out, dfAgg[dfAgg[columnInput] >= 90])
    checkEmptyDataFrame(out, dfAgg[dfAgg[columnInput] >= 99])
    return pd.DataFrame(out, index = INDEX_LIST, columns = [columnOutput])

# Append empty string if the dataframe if empty
def checkEmptyDataFrame(out, df):
    if df.empty:
        out.append("")
    else:
        out.append(df.head(1).index[0])


# First check if only the help is asked
if len(sys.argv) == 1 or sys.argv[1] in ["-h", "--help", "help"]:
    usage()

# Compute the output filenames from the first input file
inputFileNames = sys.argv[1:]
mergedFileName = re.sub('\.out\.[0-9]+', '.rounds.csv', inputFileNames[0])
latenciesFileName = re.sub('\.rounds\.csv', '.latencies.csv', mergedFileName)

# Load all the input files into one big dataframe, and merge them to have one
# averaged file containing the rounds data
dfList = [pd.read_csv(file) for file in inputFileNames]
dfConcat = pd.concat(dfList)
dfGrouped = dfConcat.groupby("round")
dfAgg = dfGrouped.aggregate(np.average)

# Prepare the field for the insertions: create a dataframe with indexes only
dfLat = pd.DataFrame(index = INDEX_LIST)
isPrimaryGossip = (dfAgg.loc[0, "nodesS"] != 0)

# Fill the latencies dataframe
if isPrimaryGossip:
    dfLat = dfLat.join(dataFrameWithLowestRounds("nodesRecv", "P+S"))
    dfLat = dfLat.join(dataFrameWithLowestRounds("nodesRecvP", "P"))
    dfLat = dfLat.join(dataFrameWithLowestRounds("nodesRecvS", "S"))
else:
    dfLat = dfLat.join(dataFrameWithLowestRounds("nodesRecv", "Norm"))

# Write the dataframes to the csv files
dfAgg.to_csv(mergedFileName)
dfLat.to_csv(latenciesFileName)

print('Generated ' + mergedFileName)
print('Generated ' + latenciesFileName)
sys.exit(0)
