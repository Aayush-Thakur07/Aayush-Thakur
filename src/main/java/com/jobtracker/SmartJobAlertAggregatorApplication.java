package com.jobtracker;

import com.jobtracker.config.FilterProperties;
import com.jobtracker.config.GmailProperties;
import com.jobtracker.config.TelegramProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({GmailProperties.class, TelegramProperties.class, FilterProperties.class})
public class SmartJobAlertAggregatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartJobAlertAggregatorApplication.class, args);
    }
}
