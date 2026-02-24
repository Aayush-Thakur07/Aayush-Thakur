package com.jobtracker.service.impl;

import com.jobtracker.model.EmailPayload;
import com.jobtracker.model.Job;
import com.jobtracker.repository.JobRepository;
import com.jobtracker.service.EmailReaderService;
import com.jobtracker.service.JobAggregationService;
import com.jobtracker.service.JobFilterService;
import com.jobtracker.service.JobParserService;
import com.jobtracker.service.TelegramNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultJobAggregationService implements JobAggregationService {

    private final EmailReaderService emailReaderService;
    private final JobParserService jobParserService;
    private final JobFilterService jobFilterService;
    private final JobRepository jobRepository;
    private final TelegramNotificationService telegramNotificationService;

    @Override
    @Transactional
    public void runAggregation() {
        List<EmailPayload> emails = emailReaderService.fetchUnreadJobEmails();
        int savedCount = 0;
        int skippedCount = 0;

        for (EmailPayload email : emails) {
            boolean saved = jobParserService.parse(email)
                    .filter(jobFilterService::matches)
                    .map(this::persistAndNotify)
                    .orElse(false);

            if (saved) {
                savedCount++;
            } else {
                skippedCount++;
            }
        }

        log.info("Aggregation completed. fetched={}, saved={}, skipped={}", emails.size(), savedCount, skippedCount);
    }

    private boolean persistAndNotify(Job job) {
        if (jobRepository.existsByLink(job.getLink())) {
            log.info("Duplicate job skipped: {}", job.getLink());
            return false;
        }

        job.setRankingScore(jobFilterService.calculateRankingScore(job));

        try {
            Job saved = jobRepository.save(job);
            telegramNotificationService.sendJobAlert(saved);
            log.info("Job saved and notification sent: id={}, title={}", saved.getId(), saved.getTitle());
            return true;
        } catch (DataIntegrityViolationException ex) {
            log.warn("Duplicate/invalid job encountered for link={}", job.getLink(), ex);
            return false;
        } catch (Exception ex) {
            log.error("Unexpected failure while processing job link={}", job.getLink(), ex);
            return false;
        }
    }
}
