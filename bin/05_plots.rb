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
        "linecolor rgb '#{self[@color - 1]}'"
    end
end


# Common code to both other functions, parse the args and ouputs common headers
def producePlot(userArgs)
    # Default values for args
    args = {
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

    if args[:plotType] == 'curves' then
        producePlotCurves(args)
    else
        producePlotBars(args)
    end
end

# Called to create the dissemination plots
def producePlotCurves(args)
    # Overwrite default titles
    titles = {}
    $filesData.each { |k, v| titles[k] = v[0] }
    args[:titles].each { |k, v| titles[k] = v }

    format = "every ::1 with linespoints pointinterval #{args[:xtics]}"

    File.open("#{args[:output]}.plot", "a") do |out|
        out.puts ""
        out.puts "# Header for curves plots"
        out.puts "set termoption dashed"
        out.puts ""
        out.puts "plot \\"

        args[:files].map { |file|
            # The column range is not the same for normal and priority gossip
            isPriorityGossip = false
            range = [*8..8]
            if ($filesData[file][1]) then
                isPriorityGossip = true
                range = [*8..10]
            end

            range.each_with_index { |column, i|
                # Add the suffix to the title if it's a priority gossip
                title = titles[file]
                if isPriorityGossip
                    title += $titlesSuffixes[i]
                end

                out.puts "\t'#{file}#{args[:inputExtension]}'" +
                    " using 1:#{column} #{format}" +
                    " #{args[:colors].next()}" +
                    " title '#{title}', \\"
            }
        }
    end

    callGNuplot(args[:output])
end

# Called to create the latencies plots
def producePlotBars(args)
    # Overwrite default titles
    titles = {}
    $filesData.each { |k, v| titles[k] = v[0] }
    args[:titles].each { |k, v| titles[k] = v }

    File.open("#{args[:output]}.plot", "a") do |out|
        out.puts ""
        out.puts "# Header for bars plots"
        out.puts "set style data histogram"
        out.puts "set style histogram cluster gap 1"
        out.puts "set style fill solid border"
        out.puts ""
        out.puts "plot \\"

        args[:files].map { |file|
            # The column range is not the same for normal and priority gossip
            isPriorityGossip = false
            range = [*2..2]
            if ($filesData[file][1]) then
                isPriorityGossip = true
                range = [*2..4]
            end

            range.each_with_index { |column, i|
                # Add the suffix to the title if it's a priority gossip
                title = titles[file]
                if isPriorityGossip
                    title += $titlesSuffixes[i]
                end

                out.puts "\t'#{file}#{args[:inputExtension]}'" +
                    " using #{column}:xtic(1)" +
                    " #{args[:colors].next()}" +
                    " title '#{title}', \\"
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
        :plotType       => "curves",
        :inputExtension => ".rounds.csv",
        :xlabel         => "Time (\#rounds)",
        :ylabel         => "CDF dissemination",
        :xrange         => "[0:10]",
        :yrange         => "[0:100]",
        :xtics          => 1,
        :ytics          => 10,
        :yFormat        => "%.0f%%",
    },

    "latencies" => {
        :plotType       => "bars",
        :inputExtension => ".latencies.csv",
        :xlabel         => "",
        :ylabel         => "Latency (\#rounds)",
        :yrange         => "[0:10]",
        :yFormat        => "%.0f",
    },
}

# Map file name -> title
$filesData = {
    "n" => ["N", false],
    "d" => ["Dup", true],
    "h" => ["Hop", true],
}
[1, 10, 100].each { |size|
    suffixN = "#{size}k"
    $filesData["n_#{suffixN}"] = ["#{suffixN} N", false]

    [0.5, 0.1, 0.01].each { |density|
        suffixP = "#{size}k_#{density}d"
        $filesData["d_#{suffixP}"] = ["#{suffixP} Dup", true]
        $filesData["h_#{suffixP}"] = ["#{suffixP} Hop", true]
    }
}

def plotAll()
    [1, 10, 100].each { |size|
        [0.5, 0.1, 0.01].each { |density|
            ["dissemination", "latencies"].each { |type|
                suffixN = "#{size}k"
                suffixP = "#{size}k_#{density}d"
                producePlot({
                    :output => "#{type}_nd_#{suffixP}",
                    :files => ["n_#{suffixN}", "d_#{suffixP}"],
                    }.merge($commonArgs["#{type}"])
                    )

                producePlot({
                    :output => "#{type}_nh_#{suffixP}",
                    :files => ["n_#{suffixN}", "h_#{suffixP}"],
                    }.merge($commonArgs["#{type}"])
                    )
            }
        }
    }
end
plotAll()

def plotDebug()
    ["dissemination", "latencies"].each { |type|
        producePlot({
            :output => "#{type}_nd",
            :files => ["n", "d"]
            }
            .merge($commonArgs["#{type}"])
            )

        producePlot({
            :output => "#{type}_nh",
            :files => ["n", "h"]
            }
            .merge($commonArgs["#{type}"])
            )
    }
end
# plotDebug()
