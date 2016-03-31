
# Common headers for all the plots
set terminal pdf linewidth 2 size 6,4 font ",18"
set datafile separator ","
set pointsize 1
set border linewidth 0.1
set grid linetype 1 linewidth 0.6 linecolor rgb "#bbbbbb"

# Header with variables
set output   "dissSecondaries_gps_0.001d.pdf"
set key      right bottom reverse Left
set format y "%.0f%%"
set xlabel   "Rounds"
set ylabel   "CDF infected Secondary nodes"
set xrange   [4:19]
set yrange   [-15:100]
set xtics    1
set ytics    10

# Headers for bar plots
# Variables for the box width and spaces between them"
bw = 0.2
space = 0
set boxwidth bw

plot \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*0):7 with linespoints pointinterval 1 linecolor rgb "#000000" dashtype 1 pointtype 2 title "One curve per update", \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*0):6:4:10:8:xtic(1) with candlesticks linecolor rgb "#000000"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*0):7:7:7:7:xtic(1) with candlesticks linecolor rgb "#000000" dashtype 1 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*1):16 with linespoints pointinterval 1 linecolor rgb "#F90101" dashtype 2 pointtype 4 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*1):15:13:19:17 with candlesticks linecolor rgb "#F90101"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*1):16:16:16:16 with candlesticks linecolor rgb "#F90101" dashtype 2 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*2):25 with linespoints pointinterval 1 linecolor rgb "#0266C8" dashtype 3 pointtype 8 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*2):24:22:28:26 with candlesticks linecolor rgb "#0266C8"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*2):25:25:25:25 with candlesticks linecolor rgb "#0266C8" dashtype 3 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*3):34 with linespoints pointinterval 1 linecolor rgb "#01A901" dashtype 4 pointtype 6 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*3):33:31:37:35 with candlesticks linecolor rgb "#01A901"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*3):34:34:34:34 with candlesticks linecolor rgb "#01A901" dashtype 4 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*4):43 with linespoints pointinterval 1 linecolor rgb "#933B00" dashtype 5 pointtype 10 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*4):42:40:46:44 with candlesticks linecolor rgb "#933B00"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*4):43:43:43:43 with candlesticks linecolor rgb "#933B00" dashtype 5 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*5):52 with linespoints pointinterval 1 linecolor rgb "#3B0093" dashtype 6 pointtype 12 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*5):51:49:55:53 with candlesticks linecolor rgb "#3B0093"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*5):52:52:52:52 with candlesticks linecolor rgb "#3B0093" dashtype 6 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*6):61 with linespoints pointinterval 1 linecolor rgb "#000000" dashtype 1 pointtype 1 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*6):60:58:64:62 with candlesticks linecolor rgb "#000000"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*6):61:61:61:61 with candlesticks linecolor rgb "#000000" dashtype 1 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*7):70 with linespoints pointinterval 1 linecolor rgb "#F90101" dashtype 2 pointtype 2 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*7):69:67:73:71 with candlesticks linecolor rgb "#F90101"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*7):70:70:70:70 with candlesticks linecolor rgb "#F90101" dashtype 2 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*8):79 with linespoints pointinterval 1 linecolor rgb "#0266C8" dashtype 3 pointtype 4 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*8):78:76:82:80 with candlesticks linecolor rgb "#0266C8"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*8):79:79:79:79 with candlesticks linecolor rgb "#0266C8" dashtype 3 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*9):88 with linespoints pointinterval 1 linecolor rgb "#01A901" dashtype 4 pointtype 8 notitle, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*9):87:85:91:89 with candlesticks linecolor rgb "#01A901"  notitle whiskerbars, \
"dup_0.001d.dissSecondaries.csv" using ($0+1.5*space*bw*9):88:88:88:88 with candlesticks linecolor rgb "#01A901" dashtype 4 notitle, \
