package com.jobtracker.scheduler;

import com.jobtracker.service.JobAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobAggregationScheduler {

    private final JobAggregationService jobAggregationService;

    @Scheduled(cron = "${job-aggregation.cron:0 */30 * * * *}")
    public void aggregateJobs() {
        log.info("Starting scheduled job aggregation run");
        jobAggregationService.runAggregation();
    }
}
