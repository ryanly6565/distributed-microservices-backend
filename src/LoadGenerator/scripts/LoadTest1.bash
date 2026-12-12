#!/bin/bash

# Switch to compiled directory to run commands
cd "$(dirname "$0")"
cd ../../../compiled

# Play around with port if you want to direct to a specific service, ex. User vs ISCS user endpoint
PORT=8081

# Run loads in parallel
# USER GET tests
#java -cp ".:../libs/*"  LoadGenerator.LoadTest USER localhost $PORT 1 GET 10000 &
#java -cp ".:../libs/*"  LoadGenerator.LoadTest USER localhost $PORT 3 GET 10000 &

# USER CREATE tests
java -cp ".:../libs/*"  LoadGenerator.LoadTest USER localhost $PORT 4 CREATE 20000 &
#java -cp ".:../libs/*"  LoadGenerator.LoadTest USER localhost $PORT 5 CREATE 250 &

wait $(jobs -p)
