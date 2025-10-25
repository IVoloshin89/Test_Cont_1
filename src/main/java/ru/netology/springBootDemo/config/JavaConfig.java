package ru.netology.springBootDemo.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.netology.springBootDemo.model.DevProfile;
import ru.netology.springBootDemo.model.ProductionProfile;
import ru.netology.springBootDemo.model.SystemProfile;

@Configuration
public class JavaConfig {
    @Bean
    @ConditionalOnProperty(name = "netology.profile.dev",
            havingValue = "true",
            matchIfMissing = true)
    public SystemProfile devProfile() {
        return new DevProfile();
    }

    @Bean
    @ConditionalOnProperty(
            name = "netology.profile.dev",
            havingValue = "false")
    public SystemProfile prodProfile() {
        return new ProductionProfile();
    }

}