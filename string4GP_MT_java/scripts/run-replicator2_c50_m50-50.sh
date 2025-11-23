#!/bin/bash

for number in {1..50}
do
sbatch replicator2_c50_m50.sh $number
done
