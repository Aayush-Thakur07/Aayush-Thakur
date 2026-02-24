package com.jobtracker.util;

import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MailContentExtractor {

    public String extractBody(Message message) throws MessagingException, IOException {
        Object content = message.getContent();
        if (content instanceof String text) {
            return text;
        }
        if (content instanceof Multipart multipart) {
            return extractFromMultipart(multipart);
        }
        return "";
    }

    private String extractFromMultipart(Multipart multipart) throws MessagingException, IOException {
        StringBuilder html = new StringBuilder();
        StringBuilder plain = new StringBuilder();

        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart bodyPart = multipart.getBodyPart(i);
            if (bodyPart.isMimeType("text/html")) {
                html.append(bodyPart.getContent());
            } else if (bodyPart.isMimeType("text/plain")) {
                plain.append(bodyPart.getContent());
            } else if (bodyPart.getContent() instanceof Multipart nested) {
                html.append(extractFromMultipart(nested));
            }
        }
        return html.isEmpty() ? plain.toString() : html.toString();
    }
}
