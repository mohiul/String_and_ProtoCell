#!/bin/bash

for number in {1..50}
do
sbatch replicator.sh $number
done

for number in {1..50}
do
sbatch transformer.sh $number
done

for number in {1..50}
do
sbatch transporter.sh $number
done

for number in {1..50}
do
sbatch translator.sh $number
done

for number in {1..50}
do
sbatch infoTransporter.sh $number
done
