package com.jobtracker.service.impl;

import com.jobtracker.config.FilterProperties;
import com.jobtracker.model.Job;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultJobFilterServiceTest {

    @Test
    void shouldMatchJobByConfiguredFilters() {
        FilterProperties properties = new FilterProperties();
        properties.setKeywords(List.of("java", "spring"));
        properties.setLocations(List.of("remote"));
        properties.setMinSalary(new BigDecimal("100000"));

        DefaultJobFilterService filter = new DefaultJobFilterService(properties);

        Job job = Job.builder()
                .title("Senior Java Spring Engineer")
                .company("Acme")
                .location("Remote - India")
                .link("https://example.com/apply")
                .salary(new BigDecimal("200000"))
                .receivedTime(LocalDateTime.now())
                .build();

        assertTrue(filter.matches(job));
        assertTrue(filter.calculateRankingScore(job) > 0);
    }
}
