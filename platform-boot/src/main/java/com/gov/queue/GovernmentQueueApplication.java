package com.gov.queue;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.gov.queue")
@MapperScan("com.gov.queue.domain.**.mapper")
public class GovernmentQueueApplication {

    public static void main(String[] args) {
        SpringApplication.run(GovernmentQueueApplication.class, args);
    }
}
