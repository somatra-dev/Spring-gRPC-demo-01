# Spring gRPC (Server + REST Client Bridge)

This project shows how to:

- run a `gRPC server` in Spring
- create a `gRPC client` using a `ManagedChannel` + generated stub
- expose a `REST controller` that calls the gRPC server

In this app, the REST controller is the client of the gRPC server.

## Overview

- HTTP REST server port: `7777`
- gRPC server port: `9090`
- Proto file: `src/main/proto/Simple.proto`
- REST controller (gRPC client): `src/main/java/com/pesexpo/springgrpc01/controller/GrpcHttpController.java`
- gRPC server implementation: `src/main/java/com/pesexpo/springgrpc01/service/GrpcServerService.java`

## How the REST Controller Connects to the gRPC Server

The connection flow is:

1. Define the gRPC contract in `src/main/proto/Simple.proto`.
2. Gradle generates Java classes and stubs (`SimpleGrpc`, `HelloRequest`, `HelloReply`).
3. `GrpcServerService` extends `SimpleGrpc.SimpleImplBase` and implements the gRPC methods (`sayHello`, `streamHello`).
4. `GrpcClientConfig` creates a `ManagedChannel` using `grpc.client.host` and `grpc.client.port`.
5. `GrpcClientConfig` creates `SimpleGrpc.SimpleBlockingStub` from that channel.
6. `GrpcHttpController` injects the stub and calls gRPC methods inside REST endpoints.

### Key Client Config (REST -> gRPC)

`src/main/java/com/pesexpo/springgrpc01/config/GrpcClientConfig.java`

- Creates the channel:
  - `ManagedChannelBuilder.forAddress(host, port)`
  - `.usePlaintext()`
- Creates the blocking stub:
  - `SimpleGrpc.newBlockingStub(channel)`

### Key REST Controller Usage

`src/main/java/com/pesexpo/springgrpc01/controller/GrpcHttpController.java`

- `/api/grpc/hello` calls `blockingStub.sayHello(...)`
- `/api/grpc/stream-hello` calls `blockingStub.streamHello(...)`
- gRPC errors are converted to HTTP status codes (`400`, `503`, `504`, etc.)

## Configuration

`src/main/resources/application.yaml`

```yaml
server:
  port: 7777

spring:
  grpc:
    server:
      port: 9090

grpc:
  client:
    host: localhost
    port: ${spring.grpc.server.port}
    deadlineMs: 3000
    streamDeadlineMs: 15000
```

Notes:

- `server.port` = REST API port
- `spring.grpc.server.port` = gRPC server port
- `grpc.client.port` points the REST controller to the gRPC server port
- In this project, the REST client connects to the gRPC server in the same application (`localhost:9090`)

## Run the Project

```bash
./gradlew bootRun
```

## Test the REST Endpoints (Client -> gRPC)

Unary call:

```bash
curl "http://localhost:7777/api/grpc/hello?name=Alice"
```

Server-streaming call:

```bash
curl "http://localhost:7777/api/grpc/stream-hello?name=Bob"
```

## Test the gRPC Server Directly

Using `grpcurl`:

```bash
grpcurl -d '{"name":"Hi"}' -plaintext localhost:9090 Simple.SayHello
```

## Example Request Flow

`GET /api/grpc/hello?name=Alice`

1. HTTP request hits `GrpcHttpController`
2. Controller builds `HelloRequest`
3. Controller calls `SimpleBlockingStub.sayHello(...)`
4. gRPC request goes to `GrpcServerService.sayHello(...)`
5. gRPC reply is returned to controller
6. Controller returns response as HTTP text

## If You Want REST to Call a Different gRPC Server

Change only these properties:

```yaml
grpc:
  client:
    host: <grpc-server-host>
    port: <grpc-server-port>
```

The REST controller code can remain the same as long as the target gRPC server uses the same `.proto` contract.
