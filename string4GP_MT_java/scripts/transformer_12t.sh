#!/bin/bash
#SBATCH --time=20:00:00
#SBATCH --account=def-kharma
#SBATCH --mem=2G
#SBATCH --cpus-per-task=8

execution=$1

/home/mohiul/projects/def-kharma/mohiul/jdk-15.0.1/bin/java \
 -jar /home/mohiul/projects/def-kharma/mohiul/protocell/src/string4GP_MT_java/jar/string4.jar \
 ../props/transformer_12t.properties $execution