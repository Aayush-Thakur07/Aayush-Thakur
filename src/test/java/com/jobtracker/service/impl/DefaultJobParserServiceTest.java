package com.jobtracker.service.impl;

import com.jobtracker.model.EmailPayload;
import com.jobtracker.model.Job;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DefaultJobParserServiceTest {

    private final DefaultJobParserService parser = new DefaultJobParserService();

    @Test
    void shouldParseStructuredHtmlEmail() {
        EmailPayload payload = EmailPayload.builder()
                .subject("Job Alert - Backend Engineer")
                .sender("alerts@example.com")
                .body("""
                        <html><body>
                        <div>Title: Senior Java Backend Engineer</div>
                        <div>Company: Acme Labs</div>
                        <div>Location: Remote - India</div>
                        <div>Salary: 2500000</div>
                        <a href='https://jobs.example.com/apply/abc123'>Apply Now</a>
                        </body></html>
                        """)
                .build();

        Optional<Job> parsed = parser.parse(payload);
        assertTrue(parsed.isPresent());
        assertEquals("Senior Java Backend Engineer", parsed.get().getTitle());
        assertEquals("Acme Labs", parsed.get().getCompany());
        assertEquals("Remote - India", parsed.get().getLocation());
        assertEquals("https://jobs.example.com/apply/abc123", parsed.get().getLink());
        assertNotNull(parsed.get().getSalary());
    }
}
