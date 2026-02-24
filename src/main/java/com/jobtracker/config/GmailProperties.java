package com.jobtracker.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "gmail")
public class GmailProperties {

    @NotBlank
    private String host;

    private int port = 993;

    @NotBlank
    private String username;

    @NotBlank
    private String appPassword;

    private String folder = "INBOX";
}
