package com.pesexpo.springgrpc01.controller;

import com.pesexpo.proto.HelloReply;
import com.pesexpo.proto.HelloRequest;
import com.pesexpo.proto.SimpleGrpc;
import com.pesexpo.springgrpc01.config.GrpcClientProperties;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/grpc")
public class GrpcHttpController {

    private static final Logger log = LoggerFactory.getLogger(GrpcHttpController.class);
    private final SimpleGrpc.SimpleBlockingStub blockingStub;
    private final GrpcClientProperties grpcClientProperties;

    public GrpcHttpController(
            SimpleGrpc.SimpleBlockingStub blockingStub,
            GrpcClientProperties grpcClientProperties
    ) {
        this.blockingStub = blockingStub;
        this.grpcClientProperties = grpcClientProperties;
    }

    @GetMapping("/hello")
    public String hello(@RequestParam String name) {
        try {
            HelloReply reply = blockingStub
                    .withDeadlineAfter(grpcClientProperties.getDeadlineMs(), TimeUnit.MILLISECONDS)
                    .sayHello(HelloRequest.newBuilder().setName(name).build());
            return reply.getMessage();
        } catch (StatusRuntimeException ex) {
            log.error("gRPC hello call failed, status={}, description={}",
                    ex.getStatus().getCode(), ex.getStatus().getDescription(), ex);
            throw toHttpException(ex);
        }
    }

    @GetMapping("/stream-hello")
    public List<String> streamHello(@RequestParam String name) {
        try {
            List<String> messages = new ArrayList<>();
            blockingStub
                    .withDeadlineAfter(grpcClientProperties.getStreamDeadlineMs(), TimeUnit.MILLISECONDS)
                    .streamHello(HelloRequest.newBuilder().setName(name).build())
                    .forEachRemaining(reply -> messages.add(reply.getMessage()));
            return messages;
        } catch (StatusRuntimeException ex) {
            log.error("gRPC streamHello call failed, status={}, description={}",
                    ex.getStatus().getCode(), ex.getStatus().getDescription(), ex);
            throw toHttpException(ex);
        }
    }

    private ResponseStatusException toHttpException(StatusRuntimeException ex) {
        HttpStatus httpStatus = switch (ex.getStatus().getCode()) {
            case INVALID_ARGUMENT -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case PERMISSION_DENIED -> HttpStatus.FORBIDDEN;
            case UNAUTHENTICATED -> HttpStatus.UNAUTHORIZED;
            case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case DEADLINE_EXCEEDED -> HttpStatus.GATEWAY_TIMEOUT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        String reason = ex.getStatus().getDescription() != null
                ? ex.getStatus().getDescription()
                : Status.Code.INTERNAL.name();
        return new ResponseStatusException(httpStatus, reason, ex);
    }
}
