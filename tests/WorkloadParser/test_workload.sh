#!/bin/bash

# Compile the code first
./runme.sh -c

# Start all services in the background
./runme.sh -u &
u_pid=$!
sleep 2  # Give some time for the service to start

./runme.sh -p &
p_pid=$!
sleep 2

./runme.sh -os &
os_pid=$!
sleep 2

./runme.sh -o &
o_pid=$!
sleep 2

echo "All services started. Running workload..."
sleep 2

# Run the workload
./runme.sh -w tests/WorkloadParser/sample_workload.txt

# After workload completes, kill the background services
echo "Workload complete. Shutting down services..."
kill $u_pid $p_pid $os_pid $o_pid

echo "Done!" 