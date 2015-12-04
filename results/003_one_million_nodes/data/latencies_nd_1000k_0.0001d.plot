
# Common headers for all the plots
set terminal pdf linewidth 5 size 6,4 font ',18'
set datafile separator ","
set pointsize 0.9
set border linewidth 0.3
set grid linetype 1 linewidth 0.6 linecolor rgb "#bbbbbb"

# Header with variables
set output   'latencies_nd_1000k_0.0001d.pdf'
set key      left top reverse Left
set format y '%.0f'
set xlabel   ''
set ylabel   'Latency (#rounds)'
set xrange   [:]
set yrange   [0:10]
set xtics    -1
set ytics    -1

# Header for bars plots
set style data histogram
set style histogram cluster gap 1
set style fill solid border

plot \
	'n_1000k.latencies.csv' using 2:xtic(1) linecolor rgb '#0266C8' title '1000k N', \
	'd_1000k_0.0001d.latencies.csv' using 2:xtic(1) linecolor rgb '#B26500' title '1000k_0.0001d Dup: P+S', \
	'd_1000k_0.0001d.latencies.csv' using 3:xtic(1) linecolor rgb '#F90101' title '1000k_0.0001d Dup: P', \
	'd_1000k_0.0001d.latencies.csv' using 4:xtic(1) linecolor rgb '#01A901' title '1000k_0.0001d Dup: S', \
