package com.jty.bs;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Intelligent Knowledge Base Q&A System — SpringBoot Entry Point
 * Scans all mapper interfaces under com.jty.bs.module
 */
@SpringBootApplication
@MapperScan("com.jty.bs.module.**.mapper")
public class JtyBsApplication {

    public static void main(String[] args) {
        SpringApplication.run(JtyBsApplication.class, args);
        System.out.println("========================================");
        System.out.println("  JtyBs Application Started Successfully!");
        System.out.println("  http://localhost:8080");
        System.out.println("========================================");
    }
}
