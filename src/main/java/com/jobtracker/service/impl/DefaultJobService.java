package com.jobtracker.service.impl;

import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.model.Job;
import com.jobtracker.repository.JobRepository;
import com.jobtracker.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DefaultJobService implements JobService {

    private final JobRepository jobRepository;

    @Override
    public List<Job> getAllJobs() {
        return jobRepository.findAllByOrderByReceivedTimeDesc();
    }

    @Override
    public List<Job> getUnappliedJobs() {
        return jobRepository.findByAppliedFalseOrderByReceivedTimeDesc();
    }

    @Override
    @Transactional
    public Job markAsApplied(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id=" + id));
        if (!job.isApplied()) {
            job.setApplied(true);
        }
        return job;
    }
}
