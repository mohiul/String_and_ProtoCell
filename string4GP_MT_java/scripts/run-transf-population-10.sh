#!/bin/bash

#for number in {1..10}
#do
#sbatch transformer.sh $number
#done

#for number in {1..10}
#do
#sbatch transformer_2kp.sh $number
#done

#for number in {1..10}
#do
#sbatch transformer_4kp.sh $number
#done

#for number in {1..10}
#do
#sbatch transformer_6kp.sh $number
#done

#for number in {1..10}
#do
#sbatch transformer_8kp.sh $number
#done

for number in {1..10}
do
sbatch transformer_10kp.sh $number
done
