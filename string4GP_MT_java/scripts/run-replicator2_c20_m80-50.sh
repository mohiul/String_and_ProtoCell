#!/bin/bash

for number in {1..50}
do
sbatch replicator2_c20_m80.sh $number
done
