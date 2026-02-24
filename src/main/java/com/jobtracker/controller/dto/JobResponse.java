package com.jobtracker.controller.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Value
@Builder
public class JobResponse {
    Long id;
    String title;
    String company;
    String location;
    String link;
    LocalDateTime receivedTime;
    boolean applied;
    BigDecimal salary;
    int rankingScore;
}
