package com.pesexpo.springgrpc01.service;

import com.pesexpo.proto.HelloReply;
import com.pesexpo.proto.HelloRequest;
import com.pesexpo.proto.SimpleGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;

@Service
class GrpcServerService extends SimpleGrpc.SimpleImplBase {

    private static final Log log = LogFactory.getLog(GrpcServerService.class);

    @Override
    public void sayHello(HelloRequest req, StreamObserver<HelloReply> responseObserver) {
        log.info("Hello " + req.getName());
        if (req.getName().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("name must not be blank")
                    .asRuntimeException());
            return;
        }
        if (req.getName().startsWith("error")) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Bad name: " + req.getName())
                    .asRuntimeException());
            return;
        }
        if (req.getName().startsWith("internal")) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Unexpected server error")
                    .asRuntimeException());
            return;
        }
        HelloReply reply = HelloReply.newBuilder().setMessage("Hello ==> " + req.getName()).build();
        responseObserver.onNext(reply);
        responseObserver.onCompleted();
    }

    @Override
    public void streamHello(HelloRequest req, StreamObserver<HelloReply> responseObserver) {
        log.info("Hello " + req.getName());
        if (req.getName().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("name must not be blank")
                    .asRuntimeException());
            return;
        }
        int count = 0;
        while (count < 10) {
            HelloReply reply = HelloReply.newBuilder().setMessage("Hello(" + count + ") ==> " + req.getName()).build();
            responseObserver.onNext(reply);
            count++;
            try {
                Thread.sleep(1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                responseObserver.onError(Status.CANCELLED
                        .withDescription("Stream interrupted")
                        .withCause(e)
                        .asRuntimeException());
                return;
            }
        }
        responseObserver.onCompleted();
    }
}
