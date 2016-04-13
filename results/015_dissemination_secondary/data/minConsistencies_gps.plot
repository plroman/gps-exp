
# Common headers for all the plots
set terminal pdf linewidth 2 size 6,4 font ",18"
set datafile separator ","
set pointsize 1
set border linewidth 0.1
set grid linetype 1 linewidth 0.6 linecolor rgb "#bbbbbb"

# Header with variables
set output   "minConsistencies_gps.pdf"
set key      left top reverse Left
set format y "%.0f%%"
set xlabel   "Node class"
set ylabel   "Minimum number of inconsistent nodes"
set xrange   [0.5:5]
set yrange   [90:100]
set xtics    
set ytics    1

# Headers for bar plots
set style data histograms
set style histogram cluster

# Variables for the box width and spaces between them"
bw = 0.15
space = 1
set boxwidth bw


plot \
"uniform.minConsistencies.csv"    using ($0+1.5*space*bw*0):2:xtic(1) with boxes linecolor rgb "#CCCCCC" fillstyle pattern 3 notitle, \
"dup_0.1d.minConsistencies.csv"   using ($0+1.5*space*bw*0):2         with boxes linecolor rgb "#FD4D4D" fillstyle pattern 3 notitle, \
"dup_0.01d.minConsistencies.csv"  using ($0+1.5*space*bw*1):2         with boxes linecolor rgb "#4F9DEA" fillstyle pattern 3 notitle, \
"dup_0.001d.minConsistencies.csv" using ($0+1.5*space*bw*2):2         with boxes linecolor rgb "#58C658" fillstyle pattern 3 notitle, \
"uniform.minConsistencies.csv"    using ($0+1.5*space*bw*0):2:5:9 with yerrorbars linecolor rgb "#000000" pointtype 2 title "Uniform", \
"dup_0.1d.minConsistencies.csv"   using ($0+1.5*space*bw*0):2:5:9 with yerrorbars linecolor rgb "#000000" pointtype 4 title "GPS: d=0.1", \
"dup_0.01d.minConsistencies.csv"  using ($0+1.5*space*bw*1):2:5:9 with yerrorbars linecolor rgb "#000000" pointtype 6 title "GPS: d=0.01", \
"dup_0.001d.minConsistencies.csv" using ($0+1.5*space*bw*2):2:5:9 with yerrorbars linecolor rgb "#000000" pointtype 8 title "GPS: d=0.001", \
