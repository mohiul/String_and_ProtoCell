#!/bin/bash

for number in {1..50}
do
sbatch transporter.sh $number
done
