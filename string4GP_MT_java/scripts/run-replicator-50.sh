#!/bin/bash

for number in {1..50}
do
sbatch replicator.sh $number
done
