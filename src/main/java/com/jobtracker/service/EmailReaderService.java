package com.jobtracker.service;

import com.jobtracker.model.EmailPayload;

import java.util.List;

public interface EmailReaderService {
    List<EmailPayload> fetchUnreadJobEmails();
}
