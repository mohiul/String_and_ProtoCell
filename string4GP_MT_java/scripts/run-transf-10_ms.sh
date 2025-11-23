#!/bin/bash

for number in {1..10}
do
sbatch transformer_10ms.sh $number
done

for number in {1..10}
do
sbatch transformer_20ms.sh $number
done

for number in {1..10}
do
sbatch transformer_40ms.sh $number
done

for number in {1..10}
do
sbatch transformer_60ms.sh $number
done

for number in {1..10}
do
sbatch transformer_80ms.sh $number
done

for number in {1..10}
do
sbatch transformer_100ms.sh $number
done
