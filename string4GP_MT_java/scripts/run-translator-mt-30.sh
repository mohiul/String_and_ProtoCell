#!/bin/bash

#for number in {1..30}
#do
#sbatch translator_mt_1.sh $number
#done

for number in {1..30}
do
sbatch translator_mt_8.sh $number
done

#for number in {1..30}
#do
#sbatch translator_mt_16.sh $number
#done

#for number in {1..30}
#do
#sbatch translator_mt_32.sh $number
#done

#for number in {1..30}
#do
#sbatch translator_mt_64.sh $number
#done

#for number in {1..30}
#do
#sbatch translator_mt_96.sh $number
#done
