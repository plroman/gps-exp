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
if ARGV.length < 1 or ["-h", "--help", "help"].include? ARGV[0]
    usage()
end

# Change to the given directory, if it exists, to find the rest of the paths
$dir = ARGV[0]
if not Dir.exists?($dir)
    STDERR.puts "Missing directory: '#{$dir}'"
    exit 2
end
Dir.chdir($dir)

# The common static header for all the plots
$header="
# Common headers for all the plots
set terminal pdf linewidth 5 size 6,4 font ',18'
set datafile separator \",\"
set pointsize 0.9
set border linewidth 0.3
set grid linetype 1 linewidth 0.6 linecolor rgb \"#bbbbbb\"
"

# Titles suffixes for priority gossip
$titlesSuffixes = [": P+S", ": P", ": S"]

# Define colors
$colors = ["#0266C8", "#B26500", "#F90101", "#01A901", "#3B0093", "#0101F9",
    "#933B00", "#000000"]
class << $colors
    attr_accessor :color
    def next()
        @color += 1
        current()
    end
    def current()
        "linecolor rgb '#{self[@color - 1]}'"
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
        :xrange         => "[:]",
        :yrange         => "[:]",
        :xlabel         => "",
        :ylabel         => "",
        :xtics          => -1,
        :ytics          => -1,
        :yFormat        => "",
    }
    userArgs.each { |k, v| args[k] = v } # overwriting default args
    args[:colors].color = args[:colorStart]

    # If one of the file doesn't exist, abort the production of this plot
    args[:files].map { |file|
        if not File.exists?("#{file}#{args[:inputExtension]}")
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
    end

    if args[:plotType] == 'dissemination' then
        producePlotDissemination(args)
    else
        producePlotLatencies(args)
    end
end

# Called to create the dissemination plots
def producePlotDissemination(args)
    # Overwrite default titles
    titles = {}
    $isFilePriority.each { |k, v| titles[k] = v[0] }
    args[:titles].each { |k, v| titles[k] = v }

    File.open("#{args[:output]}.plot", "a") do |out|
        out.puts ""
        out.puts "# Header for curves plots"
        out.puts "set termoption dashed"
        out.puts "set boxwidth 0.3"
        out.puts ""
        out.puts "plot \\"

        args[:files].map { |file|
            # The column range is not the same for simple and priority gossip
            isPriorityGossip = false
            range = *(2..2).step(7)
            if ($isFilePriority[file][1]) then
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
                if isPriorityGossip
                    title += $titlesSuffixes[i]
                end

                # Add the plot line with the given level of details
                if (args[:withWhiskerBars]) then
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using 1:#{colMedian}" +
                        " every ::1 with lines" +
                        " #{args[:colors].next()}" +
                        " title '#{title}'" +
                        ", \\"
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using 1:#{colQ1}:#{colMin}:#{colMax}:#{colQ3}" +
                        " with candlesticks" +
                        " #{args[:colors].current()}" +
                        " notitle" +
                        " whiskerbars" +
                        ", \\"
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using 1:#{colMedian}:#{colMedian}:#{colMedian}:#{colMedian}" +
                        " with candlesticks" +
                        " #{args[:colors].current()}" +
                        " notitle" +
                        ", \\"
                else
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using 1:#{colMean}" +
                        " every ::1 with linespoints pointinterval #{args[:xtics]}" +
                        " #{args[:colors].next()}" +
                        " title '#{title}'" +
                        ", \\"
                end
            }
        }
    end

    callGNuplot(args[:output])
end

# Called to create the latencies plots
def producePlotLatencies(args)
    # Overwrite default titles
    titles = {}
    $isFilePriority.each { |k, v| titles[k] = v[0] }
    args[:titles].each { |k, v| titles[k] = v }

    # Somehow the boxwidth behaves differently with errorbars/whiskerbars
    boxWidth = 1
    if (args[:withWhiskerBars]) then
        boxWidth = 0.15
    end

    File.open("#{args[:output]}.plot", "a") do |out|
        out.puts ""
        out.puts "# Header for bars plots"
        out.puts "set style data histogram"
        out.puts "set style fill pattern border"
        out.puts ""
        out.puts "# Variables for the box width and spaces between them"
        out.puts "bw = #{boxWidth}"
        out.puts "space = bw/5"
        out.puts "set boxwidth bw"
        out.puts ""
        out.puts "plot \\"

        plotCounter = -1

        args[:files].map { |file|
            # The column range is not the same for simple and priority gossip
            isPriorityGossip = false
            range = *(2..2).step(7)
            if ($isFilePriority[file][1]) then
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
                if isPriorityGossip
                    title += $titlesSuffixes[i]
                end

                # Add xtic(1) only for the first plot line
                xtic = ""
                plotCounter += 1
                if (plotCounter == 0) then
                    xtic = ":xtic(1)"
                end

                # Add the plot line with the given level of details
                if (args[:withWhiskerBars]) then
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using ($0+#{plotCounter}*(space+bw)):#{colQ1}:#{colMin}:#{colMax}:#{colQ3}#{xtic}" +
                        " with candlesticks" +
                        " #{args[:colors].next()}" +
                        " title '#{title}'" +
                        " whiskerbars" +
                        ", \\"
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using ($0+#{plotCounter}*(space+bw)):#{colMedian}:#{colMedian}:#{colMedian}:#{colMedian}" +
                        " with candlesticks" +
                        " #{args[:colors].current()}" +
                        " notitle" +
                        ", \\"
                else
                    out.puts "\t'#{file}#{args[:inputExtension]}'" +
                        " using #{colMean}#{xtic}" +
                        " #{args[:colors].next()}" +
                        " title '#{title}'" +
                        ", \\"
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


# Map file name -> [title, isPriority]
$isFilePriority = {}

# Common args between plots of the same type
$commonArgs = {
    "dissemination" => {
        :plotType       => "dissemination",
        :inputExtension => ".dissemination.csv",
        :xlabel         => "Time (rounds)",
        :ylabel         => "CDF dissemination",
        :xrange         => "[0:10]",
        :yrange         => "[0:100]",
        :xtics          => 1,
        :ytics          => 10,
        :yFormat        => "%.0f%%",
    },

    "latencies" => {
        :plotType       => "latencies",
        :inputExtension => ".latencies.csv",
        :xlabel         => "",
        :ylabel         => "Latency (rounds)",
        :xrange         => "[0:4]",
        :yrange         => "[0:10]",
        :yFormat        => "%.0f",
    },
}


def plotAll()
    ["dissemination", "latencies"].each { |type|
        [1000].each { |size|
            suffixS = "#{size}k"
            $isFilePriority["s_#{suffixS}"] = ["#{suffixS} Simple", false]

            [0.5, 0.1, 0.01].each { |density|
                suffixP = "#{size}k_#{density}d"
                $isFilePriority["d_#{suffixP}"] = ["#{suffixP} Dup", true]
                $isFilePriority["h_#{suffixP}"] = ["#{suffixP} Hop", true]

                producePlot({
                    :output => "#{type}_sd_#{suffixP}",
                    :files => ["s_#{suffixS}", "d_#{suffixP}"],
                    }.merge($commonArgs["#{type}"])
                    )

                producePlot({
                    :output => "#{type}_sh_#{suffixP}",
                    :files => ["s_#{suffixS}", "h_#{suffixP}"],
                    }.merge($commonArgs["#{type}"])
                    )
            }
        }
    }
end
plotAll()

def plotDebug()
    $isFilePriority["s"] = ["Simple", false]
    $isFilePriority["d"] = ["Dup", true]
    $isFilePriority["h"] = ["Hop", true]

    ["dissemination", "latencies"].each { |type|
        producePlot({
            :output => "#{type}_sd",
            :files => ["s", "d"]
            }
            .merge($commonArgs["#{type}"])
            )

        producePlot({
            :output => "#{type}_sh",
            :files => ["s", "h"]
            }
            .merge($commonArgs["#{type}"])
            )
    }
end
# plotDebug()
