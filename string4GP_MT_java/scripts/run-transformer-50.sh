#!/bin/bash

for number in {1..50}
do
sbatch transformer.sh $number
done
