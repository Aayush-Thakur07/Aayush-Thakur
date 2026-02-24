package com.jobtracker.controller;

import com.jobtracker.controller.dto.JobResponse;
import com.jobtracker.service.JobService;
import com.jobtracker.util.mapper.JobMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final JobMapper jobMapper;

    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs().stream().map(jobMapper::toResponse).toList());
    }

    @GetMapping("/unapplied")
    public ResponseEntity<List<JobResponse>> getUnappliedJobs() {
        return ResponseEntity.ok(jobService.getUnappliedJobs().stream().map(jobMapper::toResponse).toList());
    }

    @PutMapping("/{id}/apply")
    public ResponseEntity<JobResponse> markAsApplied(@PathVariable Long id) {
        return ResponseEntity.ok(jobMapper.toResponse(jobService.markAsApplied(id)));
    }
}
