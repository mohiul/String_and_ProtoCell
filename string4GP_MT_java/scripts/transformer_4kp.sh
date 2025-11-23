#!/bin/bash
#SBATCH --time=40:00:00
#SBATCH --account=def-kharma
#SBATCH --mem=30G
#SBATCH --cpus-per-task=8

execution=$1

/home/mohiul/projects/def-kharma/mohiul/jdk-15.0.1/bin/java -Xmx30720m \
 -jar /home/mohiul/projects/def-kharma/mohiul/protocell/src/string4GP_MT_java/jar/string4.jar \
 ../props/transformer_4kp.properties $execution