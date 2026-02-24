package com.jobtracker.service;

import com.jobtracker.model.EmailPayload;
import com.jobtracker.model.Job;

import java.util.Optional;

public interface JobParserService {
    Optional<Job> parse(EmailPayload emailPayload);
}
