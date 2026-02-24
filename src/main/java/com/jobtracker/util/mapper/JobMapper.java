package com.jobtracker.util.mapper;

import com.jobtracker.controller.dto.JobResponse;
import com.jobtracker.model.Job;
import org.springframework.stereotype.Component;

@Component
public class JobMapper {

    public JobResponse toResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .link(job.getLink())
                .receivedTime(job.getReceivedTime())
                .applied(job.isApplied())
                .salary(job.getSalary())
                .rankingScore(job.getRankingScore())
                .build();
    }
}
