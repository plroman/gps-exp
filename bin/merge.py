#! /usr/bin/env python3
# Merge several simulation outputs and create a csv for each plot

import argparse
import functools
import io
import math
import os
import re

import numpy as np
import pandas as pd


# List of operations to perform on each distribution
# One works on any list, the other is faster but only works on sorted lists
OPERATIONS = [
    ("mean", lambda x: np.mean(x)           if len(x) > 0 else np.nan),
    ("std",  lambda x: np.std(x)            if len(x) > 0 else np.nan),
    ("min",  lambda x: min(x)               if len(x) > 0 else np.nan),
    ("05th", lambda x: np.percentile(x,  5) if len(x) > 0 else np.nan),
    ("25th", lambda x: np.percentile(x, 25) if len(x) > 0 else np.nan),
    ("50th", lambda x: np.percentile(x, 50) if len(x) > 0 else np.nan),
    ("75th", lambda x: np.percentile(x, 75) if len(x) > 0 else np.nan),
    ("95th", lambda x: np.percentile(x, 95) if len(x) > 0 else np.nan),
    ("max",  lambda x: max(x)               if len(x) > 0 else np.nan)
    ]
OPERATIONS_SORTED_LIST = [
    ("mean", lambda x: sum([v for v in x]) / len(x) if len(x) > 0 else np.nan),
    ("std",  lambda x: np.std(x)                    if len(x) > 0 else np.nan),
    ("min",  lambda x: x[0]                         if len(x) > 0 else np.nan),
    ("05th", lambda x: percentile(x, 0.05)          if len(x) > 0 else np.nan),
    ("25th", lambda x: percentile(x, 0.25)          if len(x) > 0 else np.nan),
    ("50th", lambda x: percentile(x, 0.50)          if len(x) > 0 else np.nan),
    ("75th", lambda x: percentile(x, 0.75)          if len(x) > 0 else np.nan),
    ("95th", lambda x: percentile(x, 0.95)          if len(x) > 0 else np.nan),
    ("max",  lambda x: x[len(x) - 1]                if len(x) > 0 else np.nan)
    ]

# Read the arguments from the command line, use default value if none given
def initArgParser():
    parser = argparse.ArgumentParser(
        description = "Merge several simulation outputs and create a csv for each plot")
    parser.add_argument(
        "inputs",
        metavar = ".out file",
        help    = "list of .out csv files to merge (ex: simulationId.out.*)",
        nargs   = "+",
        )
    return parser.parse_args()

# percentile function with ordered list (much faster than np.percentile)
# From https://stackoverflow.com/questions/2374640/how-do-i-calculate-percentiles-with-python-numpy
def percentile(N, percent, key=lambda x:x):
    """
    Find the percentile of a list of values.

    @parameter N - is a list of values. Note N MUST BE already sorted.
    @parameter percent - a float value from 0.0 to 1.0.
    @parameter key - optional key function to compute value from each element of N.

    @return - the percentile of the values
    """
    if not N:
        return None
    k = (len(N)-1) * percent
    f = math.floor(k)
    c = math.ceil(k)
    if f == c:
        return key(N[int(k)])
    d0 = key(N[int(f)]) * (c-k)
    d1 = key(N[int(c)]) * (k-f)
    return d0+d1

# Apply 100-v to all consistencies measures to make them inconsistency measures
def transformDataframeForInconsistencies(df):
    for column in ["consist", "consistP", "consistS"]:
        df[column] = df[column].apply(lambda x: 100.0 - x if x > 0.0 else 0.0)
    return df

# Split a .out file into three dataframes, one for each contained csv
def splitCsvIntoDataframes(filename):
    # One buffer per contained csv
    bufferRounds    = io.StringIO("")
    bufferLatencies = io.StringIO("")
    bufferGossips   = io.StringIO("")
    bufferDissSec   = io.StringIO("")

    buffer = None
    with open(filename) as file:
        for line in file:
            # Skip every matched lines, and direct towards the right buffer
            if re.match("^$", line):
                continue
            if re.match("^========== ROUNDS", line):
                buffer = bufferRounds
                continue
            if re.match("^========== LATENCIES", line):
                buffer = bufferLatencies
                continue
            if re.match("^========== GOSSIPS BETWEEN CLASSES", line):
                buffer = bufferGossips
                continue
            if re.match("^========== DISSEMINATION SECONDARIES", line):
                buffer = bufferDissSec
                continue
            # Append the line to the correct buffer
            print(line, file = buffer, end = "")

    # Repositionate the cursor of each buffer
    bufferRounds.seek(0)
    bufferLatencies.seek(0)
    bufferGossips.seek(0)
    bufferDissSec.seek(0)

    # Return one dataframe per contained csv
    return (pd.read_csv(bufferRounds),
        pd.read_csv(bufferLatencies),
        pd.read_csv(bufferGossips),
        pd.read_csv(bufferDissSec))

# Create a dataframe with rounds as rows, and different stats as columns
def fillPlotDataframe(df, dfGrouped, columsNames):
    # Dataframe contains: mean, std, min, 1st guarter, median, 3rd quarter, max
    # mean, std: for errorbars (assuming gaussian distribution)
    # minimum, 1st/2nd/3rd quarter, maximum: for box and whiskerbars
    for column, name in columsNames:
        # Add one column to the dataframe for each operation (mean, std, ...)
        for suffix, function in OPERATIONS:
            agg = dfGrouped.aggregate(function).loc[:, column]
            agg.name = name + " " + suffix
            df = df.join(agg)
    return df

# round, P mean, P std, ..., S mean, S std, ..., P+S mean, P+S std, ...
# 0,
# 1,
# 2,
def disseminationCsv(dfRoundsGrouped, inputFilename, isPriorityGossip):
    # Column names for the dissemination dataframe
    columnNames = [("recvAll", "Uniform")]
    if isPriorityGossip:
        columnNames = [("recvAllP", "P"), ("recvAllS", "S"), ("recvAll", "P+S")]

    # Create the dataframe needed for the dissemination CDF plot
    dfDissemination = pd.DataFrame(index = dfRoundsGrouped.first().index)
    dfDissemination = fillPlotDataframe(dfDissemination, dfRoundsGrouped, columnNames)

    # Compute the output filename from the first input file and write the csv to it
    disseminationFilename = re.sub("\.out\.[0-9]+", ".dissemination.csv", inputFilename)
    dfDissemination.to_csv(disseminationFilename)
    print("Generated " + disseminationFilename)

# round, P mean, P std, ..., S mean, S std, ..., P+S mean, P+S std, ...
# 0,
# 1,
# 2,
def consistenciesCsv(dfRoundsGrouped, inputFilename, isPriorityGossip):
    # Column names for the consistencies df
    columnNames = [("consist", "Uniform")]
    if isPriorityGossip:
        columnNames = [("consistP", "P"), ("consistS", "S"), ("consist", "P+S")]

    # Create the dataframe needed for the consistencies CDF plot
    dfConsistencies = pd.DataFrame(index = dfRoundsGrouped.first().index)
    dfConsistencies = fillPlotDataframe(dfConsistencies, dfRoundsGrouped, columnNames)

    # Compute the output filename from the first input file and write the csv to it
    consistenciesFilename = re.sub("\.out\.[0-9]+", ".consistencies.csv", inputFilename)
    dfConsistencies.to_csv(consistenciesFilename)
    print("Generated " + consistenciesFilename)

# round, P mean, P std, ..., S mean, S std, ..., P+S mean, P+S std, ...
# 0,
# 1,
# 2,
def longestPrefixCsv(dfRoundsGrouped, inputFilename, isPriorityGossip):
    # Column names for the consistencies df
    columnNames = [("prefix", "Uniform")]
    if isPriorityGossip:
        columnNames = [("prefixP", "P"), ("prefixS", "S"), ("prefix", "P+S")]

    # Create the dataframe needed for the consistencies CDF plot
    dfPrefix = pd.DataFrame(index = dfRoundsGrouped.first().index)
    dfPrefix = fillPlotDataframe(dfPrefix, dfRoundsGrouped, columnNames)

    # Compute the output filename from the first input file and write the csv to it
    prefixFilename = re.sub("\.out\.[0-9]+", ".prefix.csv", inputFilename)
    dfPrefix.to_csv(prefixFilename)
    print("Generated " + prefixFilename)

# class, mean, std, ...
# Uniform,
# P,
# S,
# P+S,
def latenciesCsv(dfLatenciesSum, inputFilename, isPriorityGossip):
    # Row names for the latencies store and dataframe
    index = ["Uniform", "P", "S", "P+S"]

    # Initialise the latencies store
    latenciesPerClass = {}
    for classe in index:
        latenciesPerClass[classe] = []
    # Fill the store
    for (classe, latency), row in dfLatenciesSum.iterrows():
        # Doing list.extend((1,) * 10) will do the same as list.append(1) 10 times
        latenciesPerClass[classe].extend((latency,) * row.nodes)

    # Sort every list in the store
    for classe in index:
        latenciesPerClass[classe].sort()

    # Create the dataframe needed for the latencies plot
    dfLatencies = pd.DataFrame(index = index)
    for column, function in OPERATIONS_SORTED_LIST:
        # Add one column to the dataframe for each operation (mean, std, ...)
        # Do not perform the operations if the class has no latencies stored for it
        dfTmp = pd.DataFrame(
            {column: [function(latenciesPerClass[classe])
            if len(latenciesPerClass[classe]) > 0 else np.nan
            for classe in index]},
            index = index)
        dfLatencies = dfLatencies.join(dfTmp)

    # Compute the output filename from the first input file and write the csv to it
    latenciesFilename = re.sub("\.out\.[0-9]+", ".latencies.csv", inputFilename)
    dfLatencies.to_csv(latenciesFilename)
    print("Generated " + latenciesFilename)

# class, mean, std, ...
# Uniform,
# P,
# S,
# P+S,
def minConsistenciesCsv(dfRoundsList, inputFilename, isPriorityGossip):
    if len(dfRoundsList) == 0:
        return

    # Row names for the dataframe
    index = ["Uniform", "P", "S", "P+S"]

    # Column names for the consistencies store
    columnNames = [("consist", "Uniform")]
    if isPriorityGossip:
        columnNames = [("consistP", "P"), ("consistS", "S"), ("consist", "P+S")]

    # Initialise the latencies store (array per class with all the min consist per run)
    minConsistPerClass = {}
    for classe in index:
        minConsistPerClass[classe] = []

    # Fill the store with the max inconsist for each class for each run
    for dfRound in dfRoundsList:
        for column, classe in columnNames:
            minConsistPerClass[classe].append(max(dfRound.loc[:, column]))

    # Sort every list in the store
    for classe in index:
        minConsistPerClass[classe].sort()

    # Create the dataframe needed for the latencies plot
    dfminConsistencies = pd.DataFrame(index = index)
    for column, function in OPERATIONS_SORTED_LIST:
        # Add one column to the dataframe for each operation (mean, std, ...)
        # Do not perform the operations if the class has no latencies stored for it
        dfTmp = pd.DataFrame(
            {column: [function(minConsistPerClass[classe])
            if len(minConsistPerClass[classe]) > 0 else np.nan
            for classe in index]},
            index = index)
        dfminConsistencies = dfminConsistencies.join(dfTmp)

    # Compute the output filename from the first input file and write the csv to it
    minConsistenciesFilename = re.sub("\.out\.[0-9]+", ".minConsistencies.csv", inputFilename)
    dfminConsistencies.to_csv(minConsistenciesFilename)
    print("Generated " + minConsistenciesFilename)

# gossips, p2p mean, p2p std, ..., p2s mean, p2s std, ..., s2s mean, s2s std, ...
# 0,
# 1,
# 2,
def gossipsRoundsCsv(dfGossipsGrouped, inputFilename, isPriorityGossip):
    # There is no classes in uniform gossip, so skip this csv
    if not isPriorityGossip:
        return

    # Aggregate the values in the grouped dataframe
    dfGossips = pd.DataFrame(index = dfGossipsGrouped.first().index)
    dfGossips = fillPlotDataframe(dfGossips, dfGossipsGrouped, [("nodes", "")])

    dfGossipsPerRound = []
    # For each round in the dataframe, create a distinct dataframe and append
    # it to the list
    for rounde in dfGossips.index.levels[0]:
        dfGossipsOneRound = pd.DataFrame(index = dfGossips.index.levels[2])

        # For each direction (p2p, p2s, s2p, s2s) in the dataframe
        for direction in dfGossips.index.levels[1]:
            dfTmp = dfGossips.loc[rounde, :].loc[direction, :]

            # Add the direction to each column name and join it to the current
            # round dataframe
            newColumns = []
            for oldColumn in dfTmp.columns:
                newColumns.append(direction + oldColumn)
            dfTmp.columns = newColumns
            dfGossipsOneRound = dfGossipsOneRound.join(dfTmp)

        # Append the current round dataframe to the list of all rounds dataframes
        dfGossipsPerRound.append(dfGossipsOneRound)

    # Compute the output filename from the first input file and write the csv to it
    gossipsFilename = re.sub("\.out\.[0-9]+", ".{:03}r.gossips.csv", inputFilename)
    for i, df in enumerate(dfGossipsPerRound):
        filename = gossipsFilename.format(i)
        df.to_csv(filename)
    print("Generated " + gossipsFilename
        + " with {:03} in " + "{}".format(dfGossips.index.levels[0].tolist()))

# round, messageId 0 recv by S, mId 1 recv by S, mId 2 recv by S, ...
# 0,
# 1,
# 2,
def dissemSecondCsv(dfDissSecGrouped, inputFilename, isPriorityGossip):
    # There is no secondaries in uniform gossip, so skip this csv
    if not isPriorityGossip:
        return

    columnNames = []
    for column in dfDissSecGrouped.first().columns:
        columnNames.append((column, column))

    # Create the dataframe needed for the dissemination CDF plot
    dfDissSec = pd.DataFrame(index = dfDissSecGrouped.first().index)
    dfDissSec = fillPlotDataframe(dfDissSec, dfDissSecGrouped, columnNames)

    # Compute the output filename from the first input file and write the csv to it
    dissSecFilename = re.sub("\.out\.[0-9]+", ".dissSecondaries.csv", inputFilename)
    dfDissSec.to_csv(dissSecFilename)
    print("Generated " + dissSecFilename)


# Read the arguments from the command line
args = initArgParser()

# Check if all the given files exist and have the good name format (*.out.*)
for csv in args.inputs:
    if not os.path.isfile(csv):
        raise Exception("File doesn\'t exist: " + csv)
    if not re.match("^.*\.out\.[0-9]+$", csv):
        raise Exception("File doesn\'t contain \".out.\" in its name: " + csv)

# Concatenate all the dataframes of each output file, one dataframe per csv type
dfRoundsList     = []
dfLatenciesSum   = None
dfGossipsGrouped = None
dfDissSecGrouped = None
for csv in args.inputs:
    dfRound, dfLatencies, dfGossips, dfDissSec = splitCsvIntoDataframes(csv)
    dfRound = transformDataframeForInconsistencies(dfRound)
    dfRoundsList.append(dfRound)
    dfLatenciesSum   = pd.concat([dfLatenciesSum, dfLatencies])
    dfGossipsGrouped = pd.concat([dfGossipsGrouped, dfGossips])
    dfDissSecGrouped = pd.concat([dfDissSecGrouped, dfDissSec])

# Group/aggregate them
dfRoundsGrouped = pd.concat(dfRoundsList).groupby("round")
dfLatenciesSum = dfLatenciesSum.groupby(["class", "latency"]).aggregate(np.sum)
dfGossipsGrouped = dfGossipsGrouped.groupby(["round", "class2class", "gossips"])
dfDissSecGrouped = dfDissSecGrouped.groupby("round")

# Extract different columns if it's a uniform or priority gossip
isPriorityGossip = (dfRoundsGrouped.first().loc[0, "nodesS"] != 0)

# Create all the csv needed for the plots
disseminationCsv(dfRoundsGrouped,  args.inputs[0], isPriorityGossip)
consistenciesCsv(dfRoundsGrouped,  args.inputs[0], isPriorityGossip)
longestPrefixCsv(dfRoundsGrouped,  args.inputs[0], isPriorityGossip)
latenciesCsv    (dfLatenciesSum,   args.inputs[0], isPriorityGossip)
minConsistenciesCsv(dfRoundsList,  args.inputs[0], isPriorityGossip)
# gossipsRoundsCsv(dfGossipsGrouped, args.inputs[0], isPriorityGossip)
dissemSecondCsv (dfDissSecGrouped, args.inputs[0], isPriorityGossip)
