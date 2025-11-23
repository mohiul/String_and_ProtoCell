#!/bin/bash
#SBATCH --time=4-00:00:00
#SBATCH --account=def-kharma
#SBATCH --mem=40G
#SBATCH --cpus-per-task=32

execution=$1

/home/mohiul/projects/def-kharma/mohiul/jdk-15.0.1/bin/java \
 -jar /home/mohiul/projects/def-kharma/mohiul/protocell/src/string4GP_MT_java/jar/string4.jar \
 ../props/transformer_c0_m100.properties $execution