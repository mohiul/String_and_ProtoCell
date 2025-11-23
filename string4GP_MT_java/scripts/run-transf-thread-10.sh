#!/bin/bash

for number in {1..10}
do
sbatch transformer_10t.sh $number
done

for number in {1..10}
do
sbatch transformer_12t.sh $number
done

for number in {1..10}
do
sbatch transformer_16t.sh $number
done
