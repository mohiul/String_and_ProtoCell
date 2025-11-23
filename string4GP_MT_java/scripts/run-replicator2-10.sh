#!/bin/bash

for number in {1..10}
do
sbatch replicator2.sh $number
done
