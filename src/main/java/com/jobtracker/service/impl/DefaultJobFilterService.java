package com.jobtracker.service.impl;

import com.jobtracker.config.FilterProperties;
import com.jobtracker.model.Job;
import com.jobtracker.service.JobFilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DefaultJobFilterService implements JobFilterService {

    private final FilterProperties filterProperties;

    @Override
    public boolean matches(Job job) {
        String searchable = (job.getTitle() + " " + job.getCompany() + " " + job.getLocation()).toLowerCase(Locale.ROOT);
        boolean keywordMatch = filterProperties.getKeywords().isEmpty() ||
                filterProperties.getKeywords().stream().map(k -> k.toLowerCase(Locale.ROOT)).anyMatch(searchable::contains);

        boolean locationMatch = filterProperties.getLocations().isEmpty() ||
                filterProperties.getLocations().stream()
                        .map(l -> l.toLowerCase(Locale.ROOT))
                        .anyMatch(loc -> job.getLocation().toLowerCase(Locale.ROOT).contains(loc));

        BigDecimal minSalary = filterProperties.getMinSalary();
        boolean salaryMatch = minSalary == null || job.getSalary() == null || job.getSalary().compareTo(minSalary) >= 0;

        return keywordMatch && locationMatch && salaryMatch;
    }

    @Override
    public int calculateRankingScore(Job job) {
        int score = 0;
        String title = job.getTitle().toLowerCase(Locale.ROOT);

        for (String keyword : filterProperties.getKeywords()) {
            if (title.contains(keyword.toLowerCase(Locale.ROOT))) {
                score += 20;
            }
        }
        if (job.getLocation().toLowerCase(Locale.ROOT).contains("remote")) {
            score += 15;
        }
        if (job.getSalary() != null) {
            score += 10;
        }
        return Math.min(score, 100);
    }
}
