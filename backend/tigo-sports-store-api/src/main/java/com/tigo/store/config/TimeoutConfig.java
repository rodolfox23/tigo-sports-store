package com.tigo.store.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeoutConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> tomcatConnectionTimeoutCustomizer(
            @Value("${server.tomcat.connection-timeout:20000}") int connectionTimeout) {
        return factory -> factory.addConnectorCustomizers(
                connector -> connector.setProperty("connectionTimeout", String.valueOf(connectionTimeout)));
    }
}
