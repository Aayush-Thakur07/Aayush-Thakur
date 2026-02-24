package com.jobtracker.service;

import com.jobtracker.model.Job;

public interface JobFilterService {
    boolean matches(Job job);
    int calculateRankingScore(Job job);
}
