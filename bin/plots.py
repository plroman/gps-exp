#! /usr/bin/env python3
# Create the .plot and .pdf of all the graphs from the csv contained in the
# given directory

import argparse
import math
import os


# Read the arguments from the command line, use default value if none given
def initArgParser():
    parser = argparse.ArgumentParser(
        description = "Create the .plot and .pdf of all the graphs from the csv"
        + " contained in the given directory",
        formatter_class = argparse.ArgumentDefaultsHelpFormatter,
        )
    parser.add_argument(
        "directory",
        help = "directory to put the generated file in",
        )
    return parser.parse_args()


# Read the arguments from the command line
args = initArgParser()

# Change to the given directory, if it exists, to find the rest of the paths
if not os.path.isdir(args.directory):
    raise Exception("File is not a directory: " + args.directory)
os.chdir(args.directory)

# Titles suffixes for priority gossip and titles for the gossips plots
titlesPrioritySuffixes = [": P", ": S", ": P+S"]
titlesGossipsClass = ["P to P", "P to S", "S to S"]

# Map filename -> [title, isPriority]
mapFilenameTitlePriority = {}

class ClassColors:
    values = ["#000000", "#F90101", "#0266C8", "#01A901", "#933B00", "#3B0093"]
    def __init__(self):
        self.index = -1
    def next(self):
        self.index = (self.index + 1) % len(self.values)
        out = self.current()
        return out
    def current(self):
        return "linecolor rgb \"{}\"".format(self.values[self.index - 1])
colors = ClassColors()

class ClassDashTypes:
    values = [1, 2, 3, 4, 5, 6]
    def __init__(self):
        self.index = -1
    def next(self):
        self.index = (self.index + 1) % len(self.values)
        out = self.current()
        return out
    def current(self):
        return "dashtype {}".format(self.values[self.index - 1])
dashTypes = ClassDashTypes()

class ClassPointTypes:
    values = [1, 2, 4, 8, 6, 10, 12]
    def __init__(self):
        self.index = -1
    def next(self):
        self.index = (self.index + 1) % len(self.values)
        out = self.current()
        return out
    def current(self):
        return "pointtype {}".format(self.values[self.index - 1])
pointTypes = ClassPointTypes()

# Common code to both other functions, parse the args and ouputs common headers
def producePlot(userArgs):
    # Default values for args
    args = {
        "withWhiskerBars" : True,
        "plotType"        : "",
        "inputExtension"  : "",
        "output"          : "graph",
        "keyPlace"        : "left top reverse Left",
        "files"           : [],
        "titles"          : {},
        "colors"          : colors,
        "colorStart"      : 0,
        "dashTypes"       : dashTypes,
        "dashTypesStart"  : 0,
        "pointTypes"      : pointTypes,
        "pointTypeStart"  : 1,
        "xrange"          : "[:]",
        "yrange"          : "[:]",
        "xlabel"          : "",
        "ylabel"          : "",
        "xtics"           : "",
        "ytics"           : "",
        "yFormat"         : "",
        "wildcard"        : "",
    }
    # Overwrite default arguments
    args.update(userArgs)

    # Reset the counters
    args["colors"].index = args["colorStart"]
    args["dashTypes"].index = args["dashTypesStart"]
    args["pointTypes"].index = args["pointTypeStart"]

    # If one of the file doesn"t exist, abort the production of this plot
    for file in args["files"]:
        filename = file + args["inputExtension"]
        if not os.path.isfile(filename):
            print("Missing file: \"{}\"".format(filename), file = sys.stderr)
            print("Abort plot:   \"{}.plot\"".format(args["output"]), file = sys.stderr)
            print("", file = sys.stderr)
            return

    # Add the common header to the.plot file
    with open(args["output"] + ".plot", "w") as writer:
        writer.write(
"""
# Common headers for all the plots
set terminal pdf linewidth 2 size 6,4 font \",18\"
set datafile separator \",\"
set pointsize 1
set border linewidth 0.1
set grid linetype 1 linewidth 0.6 linecolor rgb \"#bbbbbb\"
""")

        writer.write(
"""
# Header with variables
set output   \"{}.pdf\"
set key      {}
set format y \"{}\"
set xlabel   \"{}\"
set ylabel   \"{}\"
set xrange   {}
set yrange   {}
set xtics    {}
set ytics    {}
"""         .format(args["output"], args["keyPlace"], args["yFormat"],
            args["xlabel"], args["ylabel"], args["xrange"], args["yrange"],
            args["xtics"], args["ytics"]))

        writer.write(args["wildcard"])

    producePlotBars(args)

# Called to create plots with bars (histogram)
def producePlotBars(args):
    # Overwrite default titles
    titles = {}
    for k, v in mapFilenameTitlePriority.items():
        titles[k] = v[0]
    for k, v in args["titles"].items():
        titles[k] = v

    # Set the boxwidth and space between them, different depending on the plot
    boxwidth = 0.2
    if args["plot"] == "latencies":
        boxwidth = 0.15
    elif not args["withWhiskerBars"]:
        boxwidth = 1

    space = 0.25
    if args["plot"] == "dissSecondaries":
        space = 0
    elif args["plot"] == "latencies":
        space = 1

    with open(args["output"] + ".plot", "a") as writer:
        # Header for bars producePlotBars
        writer.write(
"""
# Headers for bar plots
# Variables for the box width and spaces between them"
bw = {}
space = {}
set boxwidth bw

plot \\
"""         .format(boxwidth, space))

        plotLineCounter = 0

        for file in args["files"]:
            # Different ranges for the latencies/simple gossip and the other plots
            columnRange = None
            if args["plot"] == "latencies" or not mapFilenameTitlePriority[file][1]:
                columnRange = [2]
            elif args["plot"] == "dissSecondaries":
                # 10 groups of columns, first one at 2, last one at 2+9*(10-1) = 83
                columnRange = list(range(2, 2+9*(10-1)+1, 9))
            else:
                # 3 groups of columns, first one at 2, last one at 2+9*(3-1) = 20
                columnRange = list(range(2, 2+9*(3-1)+1, 9))

            for i, colMean in enumerate(columnRange):
                colStd    = colMean + 1
                colMin    = colMean + 2
                col5th    = colMean + 3
                colQ1     = colMean + 4
                colMedian = colMean + 5
                colQ3     = colMean + 6
                col95th   = colMean + 7
                colMax    = colMean + 8

                # Choose the title
                title = None
                if args["plot"] == "gossips":
                    # In gossips plot, title are in [PtoP, PtoS, StoS]
                    title = "title \"{}\"".format(titlesGossipsClass[plotLineCounter])
                elif args["plot"] == "dissSecondaries":
                    # Too many curves in dissSecondaries, print only one generic title
                    title = "notitle"
                    if plotLineCounter == 0:
                        title = "title \"One curve per update\""
                else:
                    # In latencies plot, title is just the density
                    title = "title \"{}".format(titles[file])
                    if not args["plot"] == "latencies" and mapFilenameTitlePriority[file][1]:
                        # If plot round based and priority gossip, add P/S/P+S to the title
                        title += titlesPrioritySuffixes[i]
                    title += "\""

                # Add xtic(1) only for the first plot line
                xtic = ""
                if plotLineCounter == 0:
                    xtic = ":xtic(1)"

                # Use the median in every plot except in the latencies plot, we use the mean
                colMain = colMedian
                if args["plot"] == "latencies":
                    colMain = colMean

                if args["plotType"] == "curves":
                    # Curve between each points
                    writer.write(
"""\"{}{}\" \\
    using ($0+1.5*space*bw*{}):{} \\
    with linespoints pointinterval {} {} {} {} \\
    {}, \\
"""                     .format(file, args["inputExtension"], plotLineCounter,
                            colMain, args["xtics"], args["colors"].next(),
                            args["dashTypes"].next(), args["pointTypes"].next(), title))
                else:
                    # Simple points with symbols to differentiate the bars
                    writer.write(
"""\"{}{}\" \\
    using ($0+1.5*space*bw*{}):{} \\
    with points {} {} {} \\
    {}, \\
"""                     .format(file, args["inputExtension"],
                            plotLineCounter, colMain, args["colors"].next(),
                            args["dashTypes"].next(), args["pointTypes"].next(), title))

                # Add the box and whiskers if asked
                if args["withWhiskerBars"]:
                    dash = ""

                    # For the latencies, add box and whiskers with 5th, 95th
                    # The min max whiskers will be dashed
                    if args["plot"] == "latencies":
                        dash = "dashtype 4"
                        writer.write(
"""\"{}{}\" \\
    using ($0+1.5*space*bw*{}):{}:{}:{}:{}{} \\
    with candlesticks {} \\
    notitle whiskerbars, \\
"""                         .format(file, args["inputExtension"], plotLineCounter,
                                colQ1, col5th, col95th, colQ3, xtic,
                                args["colors"].current(), title))

                    # Box and whisker bars with min, q1, q3, max
                    # This box is dashed for the latencies plot
                    writer.write(
"""\"{}{}\" \\
    using ($0+1.5*space*bw*{}):{}:{}:{}:{}{} \\
    with candlesticks {} {} \\
    notitle whiskerbars, \\
"""                     .format(file, args["inputExtension"], plotLineCounter,
                            colQ1, colMin, colMax, colQ3, xtic,
                            args["colors"].current(), dash))

                    # Small box just for the main column
                    writer.write(
"""\"{}{}\" \\
    using ($0+1.5*space*bw*{}):{}:{}:{}:{}{} \\
    with candlesticks {} {} \\
    notitle, \\
"""                     .format(file, args["inputExtension"], plotLineCounter,
                            colMain, colMain, colMain, colMain, xtic,
                            args["colors"].current(), args["dashTypes"].current()))

                # Increment counter once a plot line has been added
                plotLineCounter += 1

                # Reset plot counter if it's the simple gossip file so that
                # the columns [P, S, P+S] are displayed too
                if args["plot"] == "latencies" and not mapFilenameTitlePriority[file][1]:
                    plotLineCounter = 0

    callGNuplot(args["output"])

# Launch a gnuplot process with the generated .plot to create the pdf
def callGNuplot(filename):
    os.system("""
gnuplot < {1}.plot
if [[ $? -eq 0 ]]; then
    echo Plot ready: {0}/{1}.pdf
else
    # Gnuplot creates empty pdf file even if it fails
    rm {1}.pdf
    echo Plot failed: {0}/{1}.pdf
fi
""".format(args.directory, filename))


# Common args between plots of the same type
commonArgs = {
    "dissemination" : {
        "plot"           : "dissemination",
        "plotType"       : "curves",
        "inputExtension" : ".dissemination.csv",
        "xlabel"         : "Rounds",
        "ylabel"         : "CDF fully infected nodes",
        "yrange"         : "[0:100]",
        "xrange"         : "[10:20]",
        "xtics"          : 1,
        "ytics"          : 10,
        "yFormat"        : "%.0f%%",
    },

    "consistencies" : {
        "plot"           : "consistencies",
        "plotType"       : "curves",
        "inputExtension" : ".consistencies.csv",
        "xlabel"         : "Rounds",
        "ylabel"         : "Consistent nodes",
        "xrange"         : "[:20]",
        "yrange"         : "[92:]",
        "yFormat"        : "%.0f%%",
        "xtics"          : 1,
        "keyPlace"       : "right bottom reverse Left",
    },

    "prefix" : {
        "plot"           : "prefix",
        "plotType"       : "curves",
        "inputExtension" : ".prefix.csv",
        "xlabel"         : "Rounds",
        "ylabel"         : "Longest prefix",
        "xrange"         : "[:]",
        "yrange"         : "[0:]",
        "xtics"          : 1,
        "yFormat"        : "%.0f",
    },

    "latencies" : {
        "plot"           : "latencies",
        "plotType"       : "bars",
        "inputExtension" : ".latencies.csv",
        "xlabel"         : "Node class",
        "ylabel"         : "Delivered messages latency (rounds)",
        "xrange"         : "[0.5:5]",
        "yrange"         : "[0:15]",
        "ytics"          : 1,
        "yFormat"        : "%.0f",
    },

    "gossips" : {
        "plot"           : "gossips",
        "plotType"       : "bars",
        "inputExtension" : ".gossips.csv",
        "xlabel"         : "Number of unique messages sent",
        "ylabel"         : "Number of nodes",
        "xrange"         : "[0.5:5]", # TODO: find the end of the range?
        "yrange"         : "[1:]",
        "yFormat"        : "%.0f%%",
        "keyPlace"       : "right top reverse Left",
        # "wildcard"       : "set logscale y"
    },

    "dissSecondaries" : {
        "plot"           : "dissSecondaries",
        "plotType"       : "curves",
        "inputExtension" : ".dissSecondaries.csv",
        "xlabel"         : "Rounds",
        "ylabel"         : "CDF infected Secondary nodes",
        "yrange"         : "[-15:100]",
        "xrange"         : "[4:19]",
        "xtics"          : 1,
        "ytics"          : 10,
        "yFormat"        : "%.0f%%",
        "keyPlace"       : "right bottom reverse Left",
        "withWhiskerBar" : False,
    },
}


densities = [0.1, 0.01, 0.001]
roundsGossips = []
roundsGossips.extend(range(1, 50))

# Give a title to each file and store if it's priority gossip
mapFilenameTitlePriority["simple"] = ["Simple", False]
for density in densities:
    mapFilenameTitlePriority["dup_{}d".format(density)] = ["GPS: d={}".format(density), True]

for density in densities:
    for plot in ["dissemination", "consistencies", "prefix"]:
        producePlot({**commonArgs[plot], **{
            "output" : "{}_gps_{}d".format(plot, density),
            "files" : ["simple", "dup_{}d".format(density)],
            }})

    for plot in ["dissSecondaries"]:
        producePlot({**commonArgs[plot], **{
            "output" : "{}_gps_{}d".format(plot, density),
            "files" : ["dup_{}d".format(density)],
            }})

    for plot in ["gossips"]: 
        for ronde in roundsGossips:
            ronde = "{:03}".format(ronde)
            file = "dup_{}d.{}r".format(density, ronde)

            # Skip non existing files
            if not os.path.isfile(file + commonArgs[plot]["inputExtension"]):
                continue

            mapFilenameTitlePriority[file] = ["GPS: d={}".format(density), True]

            producePlot({**commonArgs[plot], **{
                "output" : "{}_gps_{}d_{}r".format(plot, density, ronde),
                "files" : [file],
                }})

for plot in ["latencies"]:
    # Compare simple vs all the densities versions
    files = ["simple"]
    for density in densities:
        files.append("dup_{}d".format(density))

    producePlot({**commonArgs[plot], **{
        "output" : "{}_gps".format(plot),
        "files" : files,
        }})
