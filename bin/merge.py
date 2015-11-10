#! /usr/bin/env python3
# Merge several .out csv files into one averaged csv file and create a csv
# for each plot

import argparse
import os
import re

import numpy as np
import pandas as pd


# Index list for the latency dataframe
INDEX_LIST = ["10% nodes", "50% nodes", "99% nodes"]


# Read the arguments from the command line, use default value if none given
def initArgParser():
    description = ("Merge several .out csv files into one averaged csv file"
        " and create a csv for each plot")
    parser = argparse.ArgumentParser(description = description)
    parser.add_argument(
        "outs",
        metavar = ".out file",
        help    = "list of .out csv files to merge (ex: simulationId.out.*)",
        nargs   = "+",
        )
    return parser.parse_args()

# Return a dataframe with the latencies for one column of the csv
def dataFrameWithLowestRounds(df, column):
    out = []
    checkEmptyDataFrame(out, df[df[column] >= 10])
    checkEmptyDataFrame(out, df[df[column] >= 50])
    checkEmptyDataFrame(out, df[df[column] >= 99])
    return pd.DataFrame(out, index = INDEX_LIST, columns = [column])

# Append empty string if the dataframe if empty
def checkEmptyDataFrame(out, df):
    if df.empty:
        out.append("")
    else:
        out.append(df.head(1).index[0])

# Fill a dataframe needed for a plot
def fillPlotDataframe(df, dfGrouped, columsNames):
    # Dataframe contains: mean, std, min, 1st guarter, median, 3rd quarter, max
    # mean, std: for errorbars (assuming gaussian distribution)
    # minimum, 1st/2nd/3rd quarter, maximum: for box and whiskerbars
    for column, name in columsNames:
        mean = dfGrouped.aggregate(meanEmpty).loc[:, column]
        mean.name = name + " mean"
        df = df.join(mean)

        std = dfGrouped.aggregate(stdEmpty).loc[:, column]
        std.name = name + " std"
        df = df.join(std)

        mini = dfGrouped.aggregate(minEmpty).loc[:, column]
        mini.name = name + " min"
        df = df.join(mini)

        q1 = dfGrouped.aggregate(firstQuarterEmpty).loc[:, column]
        q1.name = name + " q1"
        df = df.join(q1)

        median = dfGrouped.aggregate(medianEmpty).loc[:, column]
        median.name = name + " median"
        df = df.join(median)

        q3 = dfGrouped.aggregate(thirdQuarterEmpty).loc[:, column]
        q3.name = name + " q3"
        df = df.join(q3)

        maxi = dfGrouped.aggregate(maxEmpty).loc[:, column]
        maxi.name = name + " max"
        df = df.join(maxi)
    return df

def meanEmpty(a):
    return functionAcceptingEmpty(a, np.mean)
def stdEmpty(a):
    return functionAcceptingEmpty(a, np.std)
def minEmpty(a):
    return functionAcceptingEmpty(a, min)
def firstQuarterEmpty(a):
    return functionAcceptingEmpty(a, np.percentile, 25)
def medianEmpty(a):
    return functionAcceptingEmpty(a, np.percentile, 50)
def thirdQuarterEmpty(a):
    return functionAcceptingEmpty(a, np.percentile, 75)
def maxEmpty(a):
    return functionAcceptingEmpty(a, max)

# Apply the function to the array and tolerates empty values
def functionAcceptingEmpty(a, function, percent = None):
    for v in a:
        if v == "":
            return ""
    if percent == None:
        return function(a)
    else:
        return function(a, percent)


# Read the arguments from the command line
args = initArgParser()

# Check if all the given files exist and have the good name format (*.out.*)
for out in args.outs:
    if not os.path.isfile(out):
        raise Exception("File doesn't exist: " + out)
    if not re.match('^.*\.out\.[0-9]+$', out):
        raise Exception("File doesn't contain \'.out.\' in its name: " + out)

# Compute the output filenames from the first input file
mergedFileName = re.sub('\.out\.[0-9]+', '.merged.csv', args.outs[0])
disseminationFileName = re.sub('\.merged\.csv', '.dissemination.csv', mergedFileName)
latenciesFileName = re.sub('\.merged\.csv', '.latencies.csv', mergedFileName)
consistenciesFileName = re.sub('\.merged\.csv', '.consistencies.csv', mergedFileName)

# Load all the input files into one big dataframe, and merge them to have one
# merged dataframe containing the averaged rounds data
dfListInput = [pd.read_csv(file) for file in args.outs]
dfGrouped = pd.concat(dfListInput).groupby("round")
dfMerged = dfGrouped.aggregate(np.mean)

# Extract different columns if it's a simple or priority gossip
isPrimaryGossip = (dfMerged.loc[0, "nodesS"] != 0)
columsNames = [("recvAll", "Simple")]
if isPrimaryGossip:
    columsNames = [("recvAll", "P+S"), ("recvAllP", "P"), ("recvAllS", "S")]

# Create the dataframe needed for the dissemination CDF plot with means and
# standard deviations
dfDiss = pd.DataFrame(index = dfMerged.index)
dfDiss = fillPlotDataframe(dfDiss, dfGrouped, columsNames)

# Fill the grouped latencies dataframe, get the latencies for each run
dfListLat = []
for df in dfListInput:
    dfTmp = pd.DataFrame(index = INDEX_LIST)
    for column, name in columsNames:
        dfTmp = dfTmp.join(dataFrameWithLowestRounds(df, column))
    dfListLat.append(dfTmp)
dfLatGrouped = pd.concat(dfListLat).groupby(level = 0, sort = False)

# Create the dataframe needed for the latencies plot weth means and standard
# deviations
dfLat = pd.DataFrame(index = INDEX_LIST)
dfLat = fillPlotDataframe(dfLat, dfLatGrouped, columsNames)

# Change the column names for the consistencies df
columsNames = [("consist", "Simple")]
if isPrimaryGossip:
    columsNames = [("consist", "P+S"), ("consistP", "P"), ("consistS", "S")]

# Create the dataframe needed for the dissemination CDF plot with means and
# standard deviations
dfCons = pd.DataFrame(index = dfMerged.index)
dfCons = fillPlotDataframe(dfCons, dfGrouped, columsNames)

# Write the dataframes to the csv files
dfMerged.to_csv(mergedFileName)
dfDiss.to_csv(disseminationFileName)
dfLat.to_csv(latenciesFileName)
dfCons.to_csv(consistenciesFileName)

print('Generated ' + mergedFileName)
print('Generated ' + disseminationFileName)
print('Generated ' + latenciesFileName)
print('Generated ' + consistenciesFileName)
