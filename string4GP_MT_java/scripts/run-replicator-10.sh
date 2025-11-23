#!/bin/bash

for number in {1..10}
do
sbatch replicator.sh $number
done
