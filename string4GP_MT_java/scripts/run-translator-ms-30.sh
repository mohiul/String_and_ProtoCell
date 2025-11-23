#!/bin/bash

for number in {1..30}
do
sbatch translator_ms_2.sh $number
done

for number in {1..30}
do
sbatch translator_ms_5.sh $number
done

for number in {1..30}
do
sbatch translator_ms_10.sh $number
done

for number in {1..30}
do
sbatch translator_ms_30.sh $number
done

for number in {1..30}
do
sbatch translator_ms_50.sh $number
done

for number in {1..30}
do
sbatch translator_ms_100.sh $number
done
