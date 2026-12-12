# Usage

Before running a load test, make sure that the files have been compiled and the required services are running.

To make your own load test files, take a look at LoadTest1.bash and the format below:
```
java -cp ".:../libs/*" LoadGenerator.LoadTest <SERVICE> <HOST> <PORT> <SEED> <COMMAND> <NUMREQUESTS>
```

Note that for commands relating to the User and Product services, you may choose \<HOST> and \<PORT> to point directly
to the service rather than at the Order service.

## Parameters

### Service
Specifies which service to generate a load for. The following values are accepted:
- USER
- PRODUCT
- ORDER

### Command
The accepted values for command depend on the selected service. The following combinations are permitted:
- **USER, PRODUCT**:
  - GET
  - CREATE
  - UPDATE
  - DELETE
- **ORDER**:
    - GET
    - PLACE

## Timing
To achieve most accurate results for timing, I would recommend running the bash script using the `time` command.
For instance:

`time bash LoadTest1.bash`