#!/bin/bash

if [ $# -lt 1 ]; then
  echo "Invalid Usage: Must provide at least 2 arguments."
  exit 2
fi

cd "$(dirname "$0")"
command="$1"
if [[ $command == "-c" ]]; then
    # Install SQLite JDBC jar if not already installed
    VERSION="3.49.0.0"
    JDBC_JAR="sqlite-jdbc-3.49.0.0.jar"
    if [ ! -f "libs/$JDBC_JAR" ] ; then
        echo "Downloading SQLite JDBC jar ..."
        wget -P "libs" "https://github.com/xerial/sqlite-jdbc/releases/download/$VERSION/$JDBC_JAR"
    fi

    echo "Compiling files..."
    tmpfile=$(mktemp)
    find src -name "*.java" > $tmpfile
    javac -cp .:libs/* @"$tmpfile" -d compiled
elif [[ $command == "-u" ]]; then
    cd "compiled"
    java -cp ".:../libs/*" "UserService.UserService" "../config.json"
elif [[ $command == "-p" ]]; then
    cd "compiled"
    java -cp ".:../libs/*" "ProductService.ProductService" "../config.json"
elif [[ $command == "-os" ]]; then
    cd "compiled"
    java -cp ".:../libs/*" "OrderService.OrderService" "../config.json"
elif [[ $command == '-o' ]]; then
    cd "compiled"
    java -cp ".:../libs/*" "OrderGateway.OrderGateway" "../config.json"
elif [[ $command == "-w" ]]; then
    if [ $# -lt 2 ]; then
        echo "Invalid Usage: runme.sh -w <workload_file>"
        exit 2
    fi
    workload_file=$2
    echo $workload_file
    cd "compiled"
    java -cp ".:../libs/*" "WorkloadParser.WorkloadParser" "../$workload_file" "../config.json"
else
    echo "Unrecognized command"
    exit 2
fi
