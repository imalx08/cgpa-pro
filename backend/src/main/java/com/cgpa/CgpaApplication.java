package com.cgpa;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CgpaApplication { public static void main(String[] a) { SpringApplication.run(CgpaApplication.class, a); } }
