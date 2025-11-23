#!/bin/bash

for number in {1..30}
do
sbatch transformer_c0_m100.sh $number
done

for number in {1..30}
do
sbatch transformer_c100_m0.sh $number
done

for number in {1..30}
do
sbatch transformer_c20_m80.sh $number
done

for number in {1..30}
do
sbatch transformer_c80_m20.sh $number
done
