# Running the System

This backend program can run on one computer, or for three computers for a distributed deployment. In the distributed version, each computer runs:
- a User, Product, and Order service
- a PostgreSQL database for each of these services
- an API gateway instance

## Requirements
Each computer needs:
- Java
- Docker and Docker Compose
- Caddy on the computer serving as the public facing server

For the distributed setup, all three computers must be able to connect to each other. Caddy can also be used for the distributed version to balance client requests coming to the three gateways.

## Starting Up the Database and Compiling the Code
Clone the project repository onto the computers that are going to be used. For each step, execute the command in the project directory:

Start the PostgreSQL containers:
```shell
docker compose up -d
```

Compile the Java code:
```shell
./runme.sh -c
```

## Running On Your Local Computer
Create a `config.json` by copying config.example.json and set `VirtualMachines.locations` to:

```json
"locations": ["127.0.0.1"]
```

Start up each of the three microservices and the gateway in separate terminals:
```shell
./runme.sh -u
./runme.sh -p
./runme.sh -os
./runme.sh -o
```

This will start up the services, with requests ready to be sent to the gateway at `http://127.0.0.1:9000`. The single computer version is mainly for testing purposes.

## Running The Distributed Version
Each of the computers will run all three backend services, one gateway, and a database for each service. In each computer, start up the databases, compile the code, and start each service in separate terminals.

```shell
docker compose up -d
./runme.sh -c
./runme.sh -u
./runme.sh -p
./runme.sh -os
./runme.sh -o
```

In all three computers, create a `config.json` by copying config.example.json. In this file set `VirtualMachines.locations` to be the network addresses of the three computers, for example:

```json
"locations": [
  "computer-1-address",
  "computer-2-address",
  "computer-3-address"
]
```

This list is used for request routing, so the list should be the same for all computers.

## Balance Requests with Caddy

To use Caddy's load balancing, pick one of the computers to run Caddy on. On the chosen computer, edit the Caddyfile (specifically the line starting with `to`) to replace `computer-2` and `computer-3` with the actual addresses of the other two computers. If Caddy is running on a computer other than one of the three backend service machines, replace the localhost:9000 with the address of the first gateway computer. Start running Caddy with:

```shell
caddy run --config Caddyfile
```

This allows clients to send requests to Caddy at `http://caddy-computer-address:8081`. Without Caddy, requests can be sent directly to gateways on port `9000`.

## Network Access

For the program to work, the following connections must be allowed:

- Clients must be able to reach Caddy on port `8081`
- Caddy must be able to reach each gateway on port `9000`
- If not using Caddy, clients must be able to reach gateways on port `9000`
- Each gateway must be able to reach the User, Product, and Order services on ports `9001`, `9002`, and `9003`

Databases are locally stored on each computer.

## Stopping the Programs

The Java processes like the microservices and gateway can be stopped with `Ctrl + C`. The PostgreSQL containers can be stopped with:

```shell
docker compose down
```

To delete the database volumes:

```shell
docker compose down -v
```
