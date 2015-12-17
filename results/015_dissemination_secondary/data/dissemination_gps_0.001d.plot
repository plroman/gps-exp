
# Common headers for all the plots
set terminal pdf linewidth 2 size 6,4 font ',18'
set datafile separator ","
set pointsize 1
set border linewidth 0.1
set grid linetype 1 linewidth 0.6 linecolor rgb "#bbbbbb"

# Header with variables
set output   'dissemination_gps_0.001d.pdf'
set key      left top reverse Left
set format y '%.0f%%'
set xlabel   'Rounds'
set ylabel   'CDF infected nodes'
set xrange   [10:20]
set yrange   [0:100]
set xtics    1
set ytics    10


# Header for bars plots
# Variables for the box width and spaces between them
bw = 0.2
space = 0.5
set boxwidth bw

plot \
	'simple.dissemination.csv' using ($0+1.5*0*space*bw):7 with linespoints pointinterval 1 linecolor rgb '#000000' dashtype 1 pointtype 2 title 'Simple', \
	'simple.dissemination.csv' using ($0+1.5*0*space*bw):6:4:10:8:xtic(1) with candlesticks linecolor rgb '#000000' notitle whiskerbars, \
	'simple.dissemination.csv' using ($0+1.5*0*space*bw):7:7:7:7:xtic(1) with candlesticks linecolor rgb '#000000' dashtype 1 notitle whiskerbars, \
	'dup_0.001d.dissemination.csv' using ($0+1.5*1*space*bw):7 with linespoints pointinterval 1 linecolor rgb '#F90101' dashtype 2 pointtype 4 title 'GPS: d=0.001: P', \
	'dup_0.001d.dissemination.csv' using ($0+1.5*1*space*bw):6:4:10:8 with candlesticks linecolor rgb '#F90101' notitle whiskerbars, \
	'dup_0.001d.dissemination.csv' using ($0+1.5*1*space*bw):7:7:7:7 with candlesticks linecolor rgb '#F90101' dashtype 2 notitle whiskerbars, \
	'dup_0.001d.dissemination.csv' using ($0+1.5*2*space*bw):16 with linespoints pointinterval 1 linecolor rgb '#0266C8' dashtype 3 pointtype 8 title 'GPS: d=0.001: S', \
	'dup_0.001d.dissemination.csv' using ($0+1.5*2*space*bw):15:13:19:17 with candlesticks linecolor rgb '#0266C8' notitle whiskerbars, \
	'dup_0.001d.dissemination.csv' using ($0+1.5*2*space*bw):16:16:16:16 with candlesticks linecolor rgb '#0266C8' dashtype 3 notitle whiskerbars, \
	'dup_0.001d.dissemination.csv' using ($0+1.5*3*space*bw):25 with linespoints pointinterval 1 linecolor rgb '#01A901' dashtype 4 pointtype 6 title 'GPS: d=0.001: P+S', \
	'dup_0.001d.dissemination.csv' using ($0+1.5*3*space*bw):24:22:28:26 with candlesticks linecolor rgb '#01A901' notitle whiskerbars, \
	'dup_0.001d.dissemination.csv' using ($0+1.5*3*space*bw):25:25:25:25 with candlesticks linecolor rgb '#01A901' dashtype 4 notitle whiskerbars, \
