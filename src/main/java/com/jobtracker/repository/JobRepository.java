package com.jobtracker.repository;

import com.jobtracker.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {
    Optional<Job> findByLink(String link);

    boolean existsByLink(String link);

    List<Job> findAllByOrderByReceivedTimeDesc();

    List<Job> findByAppliedFalseOrderByReceivedTimeDesc();
}
