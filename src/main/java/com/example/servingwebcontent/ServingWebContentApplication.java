package com.example.servingwebcontent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

/**
 * The main class for the ServingWebContent application.
 * This application demonstrates how to set up servlets in a Spring Boot application.
 * 
 */
@SpringBootApplication
public class ServingWebContentApplication {

    /**
     * Registers an example servlet.
     * 
     * @return a {@link ServletRegistrationBean} for the Example servlet.
     */
    @Bean
    public ServletRegistrationBean<Example> exampleServletBean() {
        ServletRegistrationBean<Example> bean = new ServletRegistrationBean<>(new Example(), "/example/*");
        bean.setLoadOnStartup(1);
        return bean;
    }

    /**
     * Registers a Thymeleaf servlet.
     * 
     * @return a {@link ServletRegistrationBean} for the Thymeleaf servlet.
     */
    @Bean
    public ServletRegistrationBean<ThymeleafServlet> thymeleafServletBean() {
        ServletRegistrationBean<ThymeleafServlet> bean = new ServletRegistrationBean<>(new ThymeleafServlet(), "/thymeleafServlet/*");
        bean.setLoadOnStartup(1);
        return bean;
    }
    
    /**
     * The main method, used to run the application.
     * 
     * @param args command-line arguments passed to the application.
     */
    public static void main(String[] args) {
        SpringApplication.run(ServingWebContentApplication.class, args);
    }
}
