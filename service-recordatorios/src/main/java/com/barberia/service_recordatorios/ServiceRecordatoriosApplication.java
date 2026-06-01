package com.barberia.service_recordatorios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ServiceRecordatoriosApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(ServiceRecordatoriosApplication.class, args);
    }
}
