package com.jobtracker.service;

import com.jobtracker.model.Job;

public interface TelegramNotificationService {
    void sendJobAlert(Job job);
}
