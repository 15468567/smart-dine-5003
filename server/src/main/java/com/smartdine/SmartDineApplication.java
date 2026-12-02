package com.smartdine;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.smartdine.modules.**.mapper")
public class SmartDineApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartDineApplication.class, args);
    }
}
