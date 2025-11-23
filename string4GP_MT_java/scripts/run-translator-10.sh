#!/bin/bash

for number in {1..10}
do
sbatch translator.sh $number
done
