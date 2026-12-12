#!/bin/bash
./runme.sh -c
./runme.sh -u &
./runme.sh -os &
./runme.sh -o &
./runme.sh -p &
sleep 1
./runme.sh -w ./tests/WorkloadParser/workloadShutdown.txt
echo "all services should stop"
