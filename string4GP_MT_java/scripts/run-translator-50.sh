#!/bin/bash

for number in {1..50}
do
sbatch translator.sh $number
done
