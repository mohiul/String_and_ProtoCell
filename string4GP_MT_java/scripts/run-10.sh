#!/bin/bash

for number in {1..10}
do
sbatch replicator.sh $number
done

for number in {1..10}
do
sbatch transformer.sh $number
done

for number in {1..10}
do
sbatch transporter.sh $number
done
