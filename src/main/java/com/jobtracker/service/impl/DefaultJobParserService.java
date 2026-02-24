package com.jobtracker.service.impl;

import com.jobtracker.model.EmailPayload;
import com.jobtracker.model.Job;
import com.jobtracker.service.JobParserService;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class DefaultJobParserService implements JobParserService {

    private static final Pattern TITLE_PATTERN = Pattern.compile("(?i)(?:title|role|position)\\s*[:|-]\\s*([^\\n|<]+)");
    private static final Pattern COMPANY_PATTERN = Pattern.compile("(?i)(?:company|employer)\\s*[:|-]\\s*([^\\n|<]+)");
    private static final Pattern LOCATION_PATTERN = Pattern.compile("(?i)location\\s*[:|-]\\s*([^\\n|<]+)");
    private static final Pattern SALARY_PATTERN = Pattern.compile("(?i)(?:salary|ctc|compensation)\\s*[:|-]\\s*([\\d,]+(?:\\.\\d{1,2})?)");
    private static final Pattern LINK_PATTERN = Pattern.compile("https?://[^\\s\"'>]+", Pattern.CASE_INSENSITIVE);

    @Override
    public Optional<Job> parse(EmailPayload emailPayload) {
        try {
            Document doc = Jsoup.parse(emailPayload.getBody());
            String text = doc.text();

            String title = extractValue(TITLE_PATTERN, text)
                    .orElseGet(() -> firstNonEmpty(doc.selectFirst("h1"), doc.selectFirst("h2"), emailPayload.getSubject()));
            String company = extractValue(COMPANY_PATTERN, text).orElse("Unknown Company");
            String location = extractValue(LOCATION_PATTERN, text).orElse("Unknown");
            String link = extractApplyLink(doc).or(() -> extractMatch(LINK_PATTERN, emailPayload.getBody())).orElse("");
            BigDecimal salary = extractSalary(text);

            if (link.isBlank()) {
                log.warn("No apply link found in email subject='{}'", emailPayload.getSubject());
                return Optional.empty();
            }

            return Optional.of(Job.builder()
                    .title(title.trim())
                    .company(company.trim())
                    .location(location.trim())
                    .link(link.trim())
                    .salary(salary)
                    .applied(false)
                    .receivedTime(LocalDateTime.now())
                    .rankingScore(0)
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to parse email subject='{}'", emailPayload.getSubject(), ex);
            return Optional.empty();
        }
    }

    private Optional<String> extractApplyLink(Document doc) {
        for (Element anchor : doc.select("a[href]")) {
            String text = anchor.text().toLowerCase();
            if (text.contains("apply") || text.contains("view") || text.contains("job")) {
                return Optional.of(anchor.attr("href"));
            }
        }
        return Optional.empty();
    }

    private String firstNonEmpty(Element first, Element second, String fallback) {
        if (first != null && !first.text().isBlank()) return first.text();
        if (second != null && !second.text().isBlank()) return second.text();
        return fallback;
    }

    private BigDecimal extractSalary(String text) {
        return extractValue(SALARY_PATTERN, text)
                .map(raw -> raw.replaceAll("[^0-9.]", ""))
                .filter(clean -> !clean.isBlank())
                .map(BigDecimal::new)
                .orElse(null);
    }

    private Optional<String> extractValue(Pattern pattern, String input) {
        Matcher matcher = pattern.matcher(input);
        if (matcher.find() && matcher.groupCount() >= 1) {
            return Optional.ofNullable(matcher.group(1));
        }
        return Optional.empty();
    }

    private Optional<String> extractMatch(Pattern pattern, String input) {
        Matcher matcher = pattern.matcher(input);
        return matcher.find() ? Optional.of(matcher.group()) : Optional.empty();
    }
}
