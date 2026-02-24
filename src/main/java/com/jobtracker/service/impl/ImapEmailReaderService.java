package com.jobtracker.service.impl;

import com.jobtracker.config.GmailProperties;
import com.jobtracker.model.EmailPayload;
import com.jobtracker.service.EmailReaderService;
import com.jobtracker.util.MailContentExtractor;
import jakarta.mail.*;
import jakarta.mail.Flags.Flag;
import jakarta.mail.search.FlagTerm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImapEmailReaderService implements EmailReaderService {

    private static final String JOB_ALERT_SUBJECT_TOKEN = "job alert";

    private final GmailProperties gmailProperties;
    private final MailContentExtractor contentExtractor;

    @Override
    public List<EmailPayload> fetchUnreadJobEmails() {
        List<EmailPayload> emails = new ArrayList<>();
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        props.put("mail.imaps.host", gmailProperties.getHost());
        props.put("mail.imaps.port", String.valueOf(gmailProperties.getPort()));
        props.put("mail.imaps.ssl.enable", "true");

        Session session = Session.getInstance(props);
        try (Store store = session.getStore("imaps")) {
            store.connect(gmailProperties.getHost(), gmailProperties.getUsername(), gmailProperties.getAppPassword());

            Folder folder = store.getFolder(gmailProperties.getFolder());
            folder.open(Folder.READ_WRITE);
            Message[] unreadMessages = folder.search(new FlagTerm(new Flags(Flag.SEEN), false));

            for (Message message : unreadMessages) {
                try {
                    String subject = message.getSubject() == null ? "" : message.getSubject();
                    if (!subject.toLowerCase(Locale.ROOT).contains(JOB_ALERT_SUBJECT_TOKEN)) {
                        continue;
                    }

                    String body = contentExtractor.extractBody(message);
                    emails.add(EmailPayload.builder()
                            .subject(subject)
                            .sender(message.getFrom() != null && message.getFrom().length > 0 ? message.getFrom()[0].toString() : "unknown")
                            .body(body)
                            .build());

                    message.setFlag(Flag.SEEN, true);
                } catch (Exception malformedEx) {
                    log.warn("Skipping malformed email message: {}", malformedEx.getMessage(), malformedEx);
                }
            }

            folder.close(true);
        } catch (MessagingException ex) {
            log.error("Failed to read emails via IMAP", ex);
        }

        return emails;
    }
}
