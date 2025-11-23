#!/bin/bash

for number in {1..10}
do
sbatch transporter.sh $number
done
