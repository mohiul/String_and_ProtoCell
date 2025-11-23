#!/bin/bash
#SBATCH --time=336:00:00
#SBATCH --account=def-kharma
#SBATCH --mem-per-cpu=8G
#SBATCH --cpus-per-task=32

execution=$1

/home/mohiul/projects/def-kharma/mohiul/jdk-15.0.1/bin/java -Xmx8192m \
 -jar /home/mohiul/projects/def-kharma/mohiul/protocell/src/string4GP_MT_java/jar/string4.jar \
 ../props/replicator2_c20_m80.properties $execution
