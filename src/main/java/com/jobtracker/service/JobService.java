package com.jobtracker.service;

import com.jobtracker.model.Job;

import java.util.List;

public interface JobService {
    List<Job> getAllJobs();

    List<Job> getUnappliedJobs();

    Job markAsApplied(Long id);
}
