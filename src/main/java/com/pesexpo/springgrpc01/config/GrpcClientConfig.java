package com.pesexpo.springgrpc01.config;

import com.pesexpo.proto.SimpleGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GrpcClientProperties.class)
public class GrpcClientConfig {

    @Bean(destroyMethod = "shutdownNow")
    ManagedChannel grpcClientChannel(GrpcClientProperties properties) {
        return ManagedChannelBuilder.forAddress(properties.getHost(), properties.getPort())
                .usePlaintext()
                .build();
    }

    @Bean
    SimpleGrpc.SimpleBlockingStub simpleBlockingStub(ManagedChannel grpcClientChannel) {
        return SimpleGrpc.newBlockingStub(grpcClientChannel);
    }
}
