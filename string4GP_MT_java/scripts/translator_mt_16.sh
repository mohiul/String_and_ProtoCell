#!/bin/bash
#SBATCH --time=12:00:00
#SBATCH --account=def-kharma
#SBATCH --cpus-per-task=16

execution=$1

/home/mohiul/projects/def-kharma/mohiul/jdk-15.0.1/bin/java -Xmx4096m \
 -jar /home/mohiul/projects/def-kharma/mohiul/protocell/src/string4GP_MT_java/jar/string4.jar \
 ../props/translator_mt_16.properties $execution