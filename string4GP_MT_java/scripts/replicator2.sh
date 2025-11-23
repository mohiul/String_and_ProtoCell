#!/bin/bash
#SBATCH --time=20:00:00
#SBATCH --account=def-kharma
#SBATCH --mem-per-cpu=8G
#SBATCH --cpus-per-task=8

execution=$1

/home/mohiul/projects/def-kharma/mohiul/jdk-15.0.1/bin/java -Xmx8192m \
 -jar /home/mohiul/projects/def-kharma/mohiul/protocell/src/string4GP_MT_java/jar/string4.jar \
 ../props/replicator2.properties $execution