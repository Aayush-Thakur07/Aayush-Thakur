package com.jobtracker.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "job-filter")
public class FilterProperties {

    private List<String> keywords = new ArrayList<>(List.of("java", "spring", "backend", "remote"));
    private List<String> locations = new ArrayList<>(List.of("remote"));
    private BigDecimal minSalary;
}
