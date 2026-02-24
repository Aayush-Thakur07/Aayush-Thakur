package com.jobtracker.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EmailPayload {
    private String subject;
    private String sender;
    private String body;
}
