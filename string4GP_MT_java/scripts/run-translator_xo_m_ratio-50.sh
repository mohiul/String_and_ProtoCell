#!/bin/bash

for number in {1..50}
do
sbatch translator_c100_m0.sh $number
done

for number in {1..50}
do
sbatch translator_c80_m20.sh $number
done

for number in {1..50}
do
sbatch translator_c50_m50.sh $number
done

for number in {1..50}
do
sbatch translator_c20_m80.sh $number
done

for number in {1..50}
do
sbatch translator_c0_m100.sh $number
done
