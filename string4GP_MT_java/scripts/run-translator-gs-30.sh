#!/bin/bash

for number in {1..30}
do
sbatch translator_gs_100.sh $number
done

for number in {1..30}
do
sbatch translator_gs_300.sh $number
done

for number in {1..30}
do
sbatch translator_gs_700.sh $number
done

for number in {1..30}
do
sbatch translator_gs_900.sh $number
done
