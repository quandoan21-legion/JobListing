package com.example.joblisting.repository;

import com.example.joblisting.model.JobPosting;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {

    List<JobPosting> findAllByOrderByPostedDateDesc();

    List<JobPosting> findByTitleContainingIgnoreCaseOrderByPostedDateDesc(String keyword);
}
