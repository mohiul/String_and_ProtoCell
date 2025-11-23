#!/bin/bash

for number in {1..50}
do
sbatch replicator2_c80_m20.sh $number
done
