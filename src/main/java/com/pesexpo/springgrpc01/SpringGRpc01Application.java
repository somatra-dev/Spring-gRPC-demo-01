package com.pesexpo.springgrpc01;

import com.pesexpo.proto.HelloReply;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringGRpc01Application {

    public static void main(String[] args) {
        HelloReply helloReply = HelloReply.newBuilder().setMessage("Hello World!").build();
        System.out.println(helloReply.getMessage());

        SpringApplication.run(SpringGRpc01Application.class, args);
    }

}
