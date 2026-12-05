
package com.example.expedientes_juridicos;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import java.util.Date;
import java.util.TimeZone;

@SpringBootApplication
public class ExpedientesJuridicosApplication
        extends SpringBootServletInitializer
        implements CommandLineRunner {

    @Override
    protected SpringApplicationBuilder configure(
            SpringApplicationBuilder application) {
        return application.sources(ExpedientesJuridicosApplication.class);
    }

    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        System.out.println(
                "Spring Boot Application running in UTC timezone: " + new Date()
        );
    }

    public static void main(String[] args) {
        SpringApplication.run(
                ExpedientesJuridicosApplication.class, args
        );
    }

    @Override
    public void run(String... args) {
        System.out.println("--------------------------------");
        System.out.println("....Expedientes_Juridicos....");
        System.out.println("--------------------------------");
    }
}