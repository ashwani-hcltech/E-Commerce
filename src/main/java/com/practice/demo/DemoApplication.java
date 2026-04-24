package com.practice.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.util.Arrays;

@SpringBootApplication

public class DemoApplication {

    static Logger logger = LoggerFactory.getLogger(DemoApplication.class);

    public static void main(String[] args) {
        try {
            ConfigurableApplicationContext ctx = SpringApplication.run(DemoApplication.class, args);
            Environment env = ctx.getEnvironment();

            String appName = env.getProperty("spring.application.name", "application");
            String port = env.getProperty("local.server.port", env.getProperty("server.port", "8080"));
            String contextPath = env.getProperty("server.servlet.context-path", "/");
            if (!contextPath.startsWith("/")) contextPath = "/" + contextPath;

            String[] profiles = env.getActiveProfiles();
            String profileText = (profiles != null && profiles.length > 0) ? Arrays.toString(profiles) : "default";

            String url = String.format("http://localhost:%s%s", port, ("/".equals(contextPath) ? "" : contextPath));

            logger.info("{}/{} started. URL: {} | Profiles: {}", appName, env.getProperty("spring.profiles.active", ""), url, profileText);
        } catch (Throwable ex) {
            // DevTools may throw a SilentExitException to stop the current thread during a restart.
            // Don't treat that as a real startup failure — detect it by class name and return quietly.
            String exClass = ex.getClass().getName();
            if (exClass != null && exClass.contains("SilentExitException")) {
                logger.debug("DevTools triggered restart (silent exit): {}", ex.getMessage());
                return;
            }
            logger.error("Application failed to start", ex);
            throw ex;
        }
    }

}
