package com.lmda.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAutoConfiguration
@EnableAsync
@SpringBootApplication
public class LiveMatchDataAggregatorApplication {

  public static void main(String[] args) {
    SpringApplication.run(LiveMatchDataAggregatorApplication.class, args);
    System.out.println("Live Match Data Aggregator Application started successfully.");
  }
}
