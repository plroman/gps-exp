#!/usr/bin/ruby
# Create the .plot and .pdf of all the graphs from the csv contained in the
# given directory


def usage
    message = "
Usage: %s <directory>
Create the .plot and .pdf of all the graphs from the csv contained in the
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

# Change to the given directory to find the rest of the paths
DIR = ARGV[0]
Dir.chdir(DIR)
args = {}

$header="
set terminal pdf linewidth 5 dashed size 6,4 font ',18'
set datafile separator \",\"
set pointsize 0.9
set border linewidth 0.3
set grid linetype 1 linewidth 0.6 linecolor rgb \"#bbbbbb\"
"

# Map file name -> title
$default_titles = {
    "n" => "N",
    "d" => "",
    "h" => "",
    "latency" => "latency"
}

# Define colors and point types
$colors = ["#0266C8", "#B26500", "#F90101", "#01A901", "#3B0093", "#0101F9", "#933B00", "#000000"]

class << $colors
    attr_accessor :color
    def next()
        @color += 1
        "linecolor rgb '#{self[@color - 1]}'"
    end
end

# Common code to both other functions, parse the args and ouputs common headers
def function_common(user_args)
    # Default values for args
    args = {
        :output      => "graph",
        :key_place   => "left top",
        :data_file   => [1],
        :titles      => {},
        :colors      => $colors,
        :color_start => 0,
        :xrange      => "[:]",
        :yrange      => "[:]",
        :xlabel      => "",
        :ylabel      => "",
        :y_column    => 0,
        :y_format    => "",
        :ytics       => -1,
    }
    user_args.each { |k, v| args[k] = v } # overwriting default args
    args[:colors].color = args[:color_start]

    File.open("#{args[:output]}.plot", "w") do |out|
        out.puts $header
        out.puts "set output '#{args[:output]}.pdf'"
        out.puts "set key    #{args[:key_place]}"
        out.puts "set format y '#{args[:y_format]}'"
        out.puts "set xlabel '#{args[:xlabel]}'"
        out.puts "set ylabel '#{args[:ylabel]}'"
        out.puts "set xrange #{args[:xrange]}"
        out.puts "set yrange #{args[:yrange]}"
        out.puts "set ytics  #{args[:ytics]}"
    end

    return args
end

# Called to create almost all the plots
def produce_plot(user_args)
    args = function_common(user_args)

    titles = $default_titles.clone
    args[:titles].each { |k, v| titles[k] = v }
    format = "every ::1 with linespoints pointinterval 5"

    File.open("#{args[:output]}.plot", "a") do |out|
        out.puts "plot \\"

        args[:data_file].map { |i|
            out.puts "\t'#{i}.csv' using 2:#{args[:y_column]} #{format}" +
                " #{args[:colors].next()} title '#{titles[i]}', \\"
        }
    end

    system "gnuplot < #{args[:output]}.plot" +
        " && echo Plot ready: #{DIR}/#{args[:output]}.pdf"
end

# Called to create the latency plot
def produce_plot_bars(user_args)
    args = function_common(user_args)

    titles = $default_titles.clone
    args[:titles].each { |k, v| titles[k] = v }

    File.open("#{args[:output]}.plot","a") do |out|
        out.puts "set style data histogram"
        out.puts "set style histogram cluster gap 1"
        out.puts "set style fill solid border"
        out.puts "plot \\"

        args[:data_file].map { |i|
            for j in (2..5) do
                out.puts "\t'#{i}.csv' using #{j}:xtic(1)" +
                    " #{args[:colors].next()} title col, \\"
            end
        }
    end

    system "gnuplot < #{args[:output]}.plot" +
        " && echo Plot ready: #{DIR}/#{args[:output]}.pdf"
end


dissemination = {
    :xlabel   => "Time (\#rounds)",
    :ylabel   => "CDf dissemination",
    :xrange   => "[0:10]",
    :yrange   => "[0:100]",
    :ytics    => 10,
    :y_column => 4, # TODO
    :y_format => "%.0f%%",
}

latency = {
    :data_file => ["latency"],
    :xlabel    => "",
    :ylabel    => "Latency (\#rounds)",
    :yrange    => "[0:]",
    :y_column  => 3, #TODO
    :y_format  => "%.0f",
}

# produce_plot({
#     :output => "dissemination"

#     }
#     .merge(dissemination)
#     )

produce_plot_bars({
    :output => "latency",
    }
    .merge(latency)
    )
