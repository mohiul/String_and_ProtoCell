#!/bin/bash

for number in {1..30}
do
sbatch translator_ts_10.sh $number
done

for number in {1..30}
do
sbatch translator_ts_30.sh $number
done

for number in {1..30}
do
sbatch translator_ts_100.sh $number
done

for number in {1..30}
do
sbatch translator_ts_250.sh $number
done

for number in {1..30}
do
sbatch translator_ts_500.sh $number
done
