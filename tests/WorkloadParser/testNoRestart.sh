#!/bin/bash
./runme.sh -c
./runme.sh -u &
./runme.sh -os &
./runme.sh -o &
./runme.sh -p &
sleep 1
./runme.sh -w ./tests/WorkloadParser/workloadShutdown.txt
./runme.sh -u &
./runme.sh -os &
./runme.sh -o &
./runme.sh -p &
sleep 1
curl -X GET http://127.0.0.1:9000/product/1
echo "we expect this to return nothing, as we do not restart"
curl -d "{}" -X POST http://localhost:9000/shutdown  > /dev/null 2>&1

