set term pngcairo
set out "robust.png"
set xlabel "dG" font "sans, 12"
set ylabel "dP" font "sans, 12"
plot "robust.plt" with points pt 7 notitle
