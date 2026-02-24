package com.jobtracker.service.impl;

import com.jobtracker.config.TelegramProperties;
import com.jobtracker.model.Job;
import com.jobtracker.service.TelegramNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramBotNotificationService implements TelegramNotificationService {

    private final TelegramProperties telegramProperties;
    private final RestTemplate restTemplate;

    @Override
    public void sendJobAlert(Job job) {
        String url = String.format("https://api.telegram.org/bot%s/sendMessage", telegramProperties.getBotToken());
        String message = """
                🚀 *New Job Alert*\n
                *Title:* %s
                *Company:* %s
                *Location:* %s
                *Salary:* %s
                *Score:* %d/100
                *Apply:* %s
                """.formatted(
                escapeMarkdown(job.getTitle()),
                escapeMarkdown(job.getCompany()),
                escapeMarkdown(job.getLocation()),
                job.getSalary() == null ? "N/A" : job.getSalary(),
                job.getRankingScore(),
                job.getLink()
        );

        Map<String, Object> payload = new HashMap<>();
        payload.put("chat_id", telegramProperties.getChatId());
        payload.put("text", message);
        payload.put("parse_mode", "Markdown");
        payload.put("disable_web_page_preview", true);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            restTemplate.postForEntity(url, new HttpEntity<>(payload, headers), String.class);
        } catch (RestClientException ex) {
            log.error("Failed to send Telegram notification for job id={}", job.getId(), ex);
        }
    }

    private String escapeMarkdown(String value) {
        return value == null ? "" : value
                .replace("_", "\\_")
                .replace("*", "\\*")
                .replace("[", "\\[")
                .replace("]", "\\]");
    }
}
