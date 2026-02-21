package com.pesexpo.springgrpc01.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "grpc.client")
public class GrpcClientProperties {

    private String host = "localhost";
    private int port = 7777;
    private long deadlineMs = 3000L;
    private long streamDeadlineMs = 15000L;

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public long getDeadlineMs() {
        return deadlineMs;
    }

    public void setDeadlineMs(long deadlineMs) {
        this.deadlineMs = deadlineMs;
    }

    public long getStreamDeadlineMs() {
        return streamDeadlineMs;
    }

    public void setStreamDeadlineMs(long streamDeadlineMs) {
        this.streamDeadlineMs = streamDeadlineMs;
    }
}
