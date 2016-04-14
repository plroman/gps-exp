
# Common headers for all the plots
set terminal pdf linewidth 2 size 6,4 font ",18"
set datafile separator ","
set pointsize 1
set border linewidth 0.1
set grid linetype 1 linewidth 0.6 linecolor rgb "#bbbbbb"

# Header with variables
set output   "consistencies_gps_0.001d.pdf"
set key      right bottom reverse Left
set format y "%.0f%%"
set xlabel   "Rounds"
set ylabel   "Number of consistent nodes"
set xrange   [:20]
set yrange   [92:]
set xtics    1
set ytics    

# Headers for bar plots
# Variables for the box width and spaces between them"
bw = 0.2
space = 0.25
set boxwidth bw

plot \
"uniform.consistencies.csv" using ($0+1.5*space*bw*0):7 with linespoints pointinterval 1 linecolor rgb "#000000" dashtype 1 pointtype 2 title "Uniform", \
"uniform.consistencies.csv" using ($0+1.5*space*bw*0):6:4:10:8:xtic(1) with candlesticks linecolor rgb "#000000"  notitle whiskerbars, \
"uniform.consistencies.csv" using ($0+1.5*space*bw*0):7:7:7:7:xtic(1) with candlesticks linecolor rgb "#000000" dashtype 1 notitle, \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*1):7 with linespoints pointinterval 1 linecolor rgb "#F90101" dashtype 2 pointtype 4 title "GPS: d=0.001: P", \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*1):6:4:10:8 with candlesticks linecolor rgb "#F90101"  notitle whiskerbars, \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*1):7:7:7:7 with candlesticks linecolor rgb "#F90101" dashtype 2 notitle, \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*2):16 with linespoints pointinterval 1 linecolor rgb "#0266C8" dashtype 3 pointtype 8 title "GPS: d=0.001: S", \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*2):15:13:19:17 with candlesticks linecolor rgb "#0266C8"  notitle whiskerbars, \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*2):16:16:16:16 with candlesticks linecolor rgb "#0266C8" dashtype 3 notitle, \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*3):25 with linespoints pointinterval 1 linecolor rgb "#01A901" dashtype 4 pointtype 6 title "GPS: d=0.001: P+S", \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*3):24:22:28:26 with candlesticks linecolor rgb "#01A901"  notitle whiskerbars, \
"dup_0.001d.consistencies.csv" using ($0+1.5*space*bw*3):25:25:25:25 with candlesticks linecolor rgb "#01A901" dashtype 4 notitle, \
