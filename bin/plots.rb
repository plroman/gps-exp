#! /usr/bin/ruby
# Create the .plot and .pdf of all the graphs from the csv contained in the
# given directory

def usage
    message = "
Usage: %s <directory>
Create the .plot and .pdf of all the graphs from the csvs contained in the
given directory

Parameters:
    <directory>
        directory containing all the needed csv

Script options:
    -h, --help
        display this message
" % [File.basename(__FILE__)]
    STDERR.puts message
    exit 2
end


# First check if only the help is asked
if ARGV.length < 1 or ["-h", "--help", "help"].include? ARGV[0] then
    usage()
end

# Change to the given directory, if it exists, to find the rest of the paths
$dir = ARGV[0]
if not Dir.exists?($dir) then
    STDERR.puts "Missing directory: '#{$dir}'"
    exit 2
end
Dir.chdir($dir)

# The common static header for all the plots
$header="
# Common headers for all the plots
set terminal pdf linewidth 2 size 6,4 font ',18'
set datafile separator \",\"
set pointsize 1
set border linewidth 0.1
set grid linetype 1 linewidth 0.6 linecolor rgb \"#bbbbbb\"
"

# Titles suffixes for priority gossip and titles for the gossips plots
$titlesPrioritySuffixes = [": P", ": S", ": P+S"]
$titlesGossipsClass = ["P to P", "P to S", "S to S"]

# Map filename -> [title, isPriority]
$mapFilenameTitlePriority = {}

# Define colors
$colors = ["#000000", "#F90101", "#0266C8", "#01A901", "#933B00", "#3B0093"]
class << $colors
    attr_accessor :index
    def next()
        @index += 1
        current()
    end
    def current()
        "linecolor rgb '#{self[@index - 1]}'"
    end
end

# Define curves point types
$pointTypes = [1, 2, 4, 6, 8, 12, 10, 14]
class << $pointTypes
    attr_accessor :index
    def next()
        @index += 1
        current()
    end
    def current()
        "pointtype #{self[@index - 1]}"
    end
end

# Define curves point types
$dashTypes = [1, 2, 3, 4, 5, 6, 7 ,8, 9 ,10]
class << $dashTypes
    attr_accessor :index
    def next()
        @index += 1
        current()
    end
    def current()
        "dashtype #{self[@index - 1]}"
    end
end

# Common code to both other functions, parse the args and ouputs common headers
def producePlot(userArgs)
    # Default values for args
    args = {
        :withWhiskerBars=> true,
        :plotType       => "",
        :inputExtension => "",
        :output         => "graph",
        :keyPlace       => "left top reverse Left",
        :files          => [],
        :titles         => {},
        :colors         => $colors,
        :colorStart     => 0,
        :dashTypes      => $dashTypes,
        :dashTypesStart => 0,
        :pointTypes     => $pointTypes,
        :pointTypeStart => 0,
        :xrange         => "[:]",
        :yrange         => "[:]",
        :xlabel         => "",
        :ylabel         => "",
        :xtics          => "",
        :ytics          => "",
        :yFormat        => "",
        :wildcard       => "",
    }
    # Overwrite default arguments
    userArgs.each { |k, v| args[k] = v }
    # Reset the counters
    args[:colors].index = args[:colorStart]
    args[:dashTypes].index = args[:dashTypesStart]
    args[:pointTypes].index = args[:pointTypeStart]

    # If one of the file doesn't exist, abort the production of this plot
    args[:files].map { |file|
        if not File.exists?("#{file}#{args[:inputExtension]}") then
            STDERR.puts "Missing file: '#{file}#{args[:inputExtension]}'"
            STDERR.puts "Abort plot:   '#{args[:output]}.plot'"
            STDERR.puts ""
            return
        end
    }

    # Add the common header to the .plot file
    File.open("#{args[:output]}.plot", "w") do |out|
        out.puts $header
        out.puts ""
        out.puts "# Header with variables"
        out.puts "set output   '#{args[:output]}.pdf'"
        out.puts "set key      #{args[:keyPlace]}"
        out.puts "set format y '#{args[:yFormat]}'"
        out.puts "set xlabel   '#{args[:xlabel]}'"
        out.puts "set ylabel   '#{args[:ylabel]}'"
        out.puts "set xrange   #{args[:xrange]}"
        out.puts "set yrange   #{args[:yrange]}"
        out.puts "set xtics    #{args[:xtics]}"
        out.puts "set ytics    #{args[:ytics]}"
        out.puts "#{args[:wildcard]}"
    end

    if args[:plotType] == 'curves' then
        producePlotCurves(args)
    else
        producePlotBars(args)
    end
end

# Called to create plots with curves
def producePlotCurves(args)
    # Overwrite default titles
    titles = {}
    $mapFilenameTitlePriority.each { |k, v| titles[k] = v[0] }
    args[:titles].each { |k, v| titles[k] = v }

    File.open("#{args[:output]}.plot", "a") do |out|
        out.puts ""
        out.puts "# Header for curves plots"
        out.puts "set boxwidth 0.2"
        out.puts ""
        out.puts "plot \\"

        args[:files].map { |file|
            # The column range is not the same for simple and priority gossip
            isPriorityGossip = false
            range = *(2..2).step(7)
            if $mapFilenameTitlePriority[file][1] then
                isPriorityGossip = true
                range = *(2..16).step(7)
            end

            range.each_with_index { |colMean, i|
                colStd    = colMean + 1
                colMin    = colMean + 2
                colQ1     = colMean + 3
                colMedian = colMean + 4
                colQ3     = colMean + 5
                colMax    = colMean + 6

                # Add the suffix to the title if it's a priority gossip
                title = titles[file]
                title += $titlesPrioritySuffixes[i] if isPriorityGossip

                # Line of means with symbols to differentiate them
                out.puts "\t'#{file}#{args[:inputExtension]}'" +
                    " using 1:#{colMean}" +
                    " with linespoints pointinterval #{args[:xtics]}" +
                    " #{args[:colors].next()}" +
                    " #{args[:dashTypes].next()}" +
                    " #{args[:pointTypes].next()}" +
                    " title '#{title}'" +
                    ", \\"

                if args[:withWhiskerBars] then
                    # Box and whisker bars with min, q1, q3, max
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using 1:#{colQ1}:#{colMin}:#{colMax}:#{colQ3}" +
                        " with candlesticks" +
                        " #{args[:colors].current()}" +
                        " notitle" +
                        " whiskerbars" +
                        ", \\"
                    # Small box just for the mean
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using 1:#{colMean}:#{colMean}:#{colMean}:#{colMean}" +
                        " with candlesticks" +
                        " #{args[:colors].current()}" +
                        " notitle" +
                        ", \\"
                end
            }
        }
    end

    callGNuplot(args[:output])
end

# Called to create plots with bars (histogram)
def producePlotBars(args)
    # Overwrite default titles
    titles = {}
    $mapFilenameTitlePriority.each { |k, v| titles[k] = v[0] }
    args[:titles].each { |k, v| titles[k] = v }

    # Somehow the boxwidth behaves differently with whiskerbars
    boxWidth = 1
    boxWidth = 0.15 if args[:withWhiskerBars]

    File.open("#{args[:output]}.plot", "a") do |out|
        out.puts ""
        out.puts "# Header for bars plots"
        out.puts "# Variables for the box width and spaces between them"
        out.puts "bw = #{boxWidth}"
        out.puts "space = bw/5"
        out.puts "set boxwidth bw"
        out.puts ""
        out.puts "plot \\"

        plotLineCounter = 0

        args[:files].map { |file|
            # Different ranges for the latencies/simple gossip and the other plots
            range = nil
            if args[:plot] == "latencies" or not $mapFilenameTitlePriority[file][1] then
                range = *(2..2).step(7)
            else
                range = *(2..16).step(7)
            end

            range.each_with_index { |colMean, i|
                colStd    = colMean + 1
                colMin    = colMean + 2
                colQ1     = colMean + 3
                colMedian = colMean + 4
                colQ3     = colMean + 5
                colMax    = colMean + 6

                # Choose the title
                title = nil
                if args[:plot] == "gossips"
                    # In gossips plot, title are in [PtoP, PtoS, StoS]
                    title = $titlesGossipsClass[plotLineCounter]
                else
                    # In latencies plot, title is just the density
                    title = titles[file]
                    if not args[:plot] == "latencies" and $mapFilenameTitlePriority[file][1]
                        # If plot round based and priority gossip, add P/S/P+S to the title
                        title += $titlesPrioritySuffixes[i]
                    end
                end

                # Add xtic(1) only for the first plot line
                xtic = ""
                xtic = ":xtic(1)" if plotLineCounter == 0

                # Means with symbols to differentiate them
                out.puts "\t'#{file}#{args[:inputExtension]}'" +
                    " using ($0+1.5*#{plotLineCounter}*(space+bw)):#{colMean}" +
                    " with points" +
                    " #{args[:colors].next()}" +
                    " #{args[:pointTypes].next()}" +
                    " title '#{title}'" +
                    ", \\"

                # Add the plot line with the given level of details
                if args[:withWhiskerBars] then
                    # Box and whisker bars with min, q1, q3, max
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using ($0+1.5*#{plotLineCounter}*(space+bw)):#{colQ1}:#{colMin}:#{colMax}:#{colQ3}#{xtic}" +
                        " with candlesticks" +
                        " #{args[:colors].current()}" +
                        " notitle" +
                        " whiskerbars" +
                        ", \\"
                    # Small box just for the mean
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using ($0+1.5*#{plotLineCounter}*(space+bw)):#{colMean}:#{colMean}:#{colMean}:#{colMean}#{xtic}" +
                        " with candlesticks" +
                        " #{args[:colors].current()}" +
                        " #{args[:dashTypes].next()}" +
                        " notitle" +
                        " whiskerbars" +
                        ", \\"
                end

                # Increment counter once a plot line has been added
                plotLineCounter += 1

                # Reset plot counter if it's the simple gossip file so that
                # the columns [P, S, P+S] are displayed too
                if args[:plot] == "latencies" and not $mapFilenameTitlePriority[file][1] then
                    plotLineCounter = 0
                end
            }
        }
    end

    callGNuplot(args[:output])
end

# Launch a gnuplot process with the generated .plot to create the pdf
def callGNuplot(fileName)
    system "gnuplot < #{fileName}.plot && echo Plot ready: #{$dir}/#{fileName}.pdf"
end


# Common args between plots of the same type
$commonArgs = {
    "dissemination" => {
        :plot           => "dissemination",
        :plotType       => "curves",
        :inputExtension => ".dissemination.csv",
        :xlabel         => "Time (rounds)",
        :ylabel         => "CDF dissemination",
        :yrange         => "[0:100]",
        :xrange         => "[8:17]",
        :xtics          => 1,
        :ytics          => 10,
        :yFormat        => "%.0f%%",
    },

    "consistencies" => {
        :plot           => "consistencies",
        :plotType       => "curves",
        :inputExtension => ".consistencies.csv",
        :xlabel         => "Time (rounds)",
        :ylabel         => "Consistency",
        :yFormat        => "%.3f%%",
        :xtics          => 1,
        :keyPlace       => "right bottom reverse Left",
    },

    "prefix" => {
        :plot           => "prefix",
        :plotType       => "curves",
        :inputExtension => ".prefix.csv",
        :xlabel         => "Time (rounds)",
        :ylabel         => "Longest prefix",
        :yrange         => "[0:]",
        :xtics          => 1,
        :yFormat        => "%.0f",
    },

    "latencies" => {
        :plot           => "latencies",
        :plotType       => "bars",
        :inputExtension => ".latencies.csv",
        :xlabel         => "Node class",
        :ylabel         => "Messages latency (rounds)",
        :xrange         => "[0.5:5]",
        :yrange         => "[0:10]",
        :ytics          => 1,
        :yFormat        => "%.0f",
    },

    "gossips" => {
        :plot           => "gossips",
        :plotType       => "bars",
        :inputExtension => ".gossips.csv",
        :xlabel         => "Number of unique messages sent",
        :ylabel         => "Number of nodes",
        :xrange         => "[0.5:]", # TODO: find the end of the range?
        :yrange         => "[1:]",
        :yFormat        => "%.0f",
        :keyPlace       => "right top reverse Left",
        :wildcard       => "set logscale y"
    },
}


def plotDebug()

end
# plotDebug()


def plotAll()
    densities = [0.1, 0.01, 0.001]
    roundsGossips = []
    roundsGossips.push(*(2..5))
    roundsGossips.push(*(12..17))

    # Give a title to each file and store if it's priority gossip
    $mapFilenameTitlePriority["simple"] = ["Simple", false]
    densities.each { |density|
        $mapFilenameTitlePriority["dup_#{density}d"] = ["GPS: d=#{density}", true]
        $mapFilenameTitlePriority["hop_#{density}d"] = ["Hop: d=#{density}", true]
    }

    densities.each { |density|
        ["dissemination", "consistencies", "prefix"].each { |plot|

            producePlot({
                :output => "#{plot}_sd_#{density}d",
                :files => ["simple", "dup_#{density}d"],
                }.merge($commonArgs[plot])
                )

            # producePlot({
            #     :output => "#{plot}_sh_#{density}d",
            #     :files => ["simple", "hop_#{density}d"],
            #     }.merge($commonArgs[plot])
            #     )
        }

        ["gossips"].each { |plot|
            roundsGossips.each { |round|
                round = "%03d" % round
                $mapFilenameTitlePriority["dup_#{density}d.#{round}r"] = ["GPS: d=#{density}", true]

                producePlot({
                    :output => "#{plot}_#{density}d_#{round}r",
                    :files => ["dup_#{density}d.#{round}r"],
                    }.merge($commonArgs[plot])
                    )
            }
        }
    }

    ["latencies"].each { |plot|
        # Compare simple vs all the densities versions
        $files = ["simple"]
        densities.each { |density|
            $files << "dup_#{density}d"
        }

        producePlot({
            :output => "#{plot}_sd",
            :files => $files,
            }.merge($commonArgs[plot])
            )
    }
end
plotAll()
