#!/bin/bash

for number in {1..50}
do
sbatch infoTransporter.sh $number
done
