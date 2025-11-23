#!/bin/bash

for number in {1..10}
do
sbatch transformer_st.sh $number
done
