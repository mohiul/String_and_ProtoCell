#!/bin/bash
#SBATCH --time=2:00:00
#SBATCH --account=def-kharma
#SBATCH --mem=5G

execution=$1

/home/mohiul/projects/def-kharma/mohiul/jdk-15.0.1/bin/java -Xmx5120m \
 -jar /home/mohiul/projects/def-kharma/mohiul/protocell/src/string4GP_MT_java/jar/string4.jar \
 ../input.properties $execution
