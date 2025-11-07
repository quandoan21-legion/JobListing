package com.example.joblisting.controller;

import com.example.joblisting.model.Company;
import com.example.joblisting.model.JobPosting;
import com.example.joblisting.model.JobType;
import com.example.joblisting.repository.CompanyRepository;
import com.example.joblisting.repository.JobPostingRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/jobs")
public class JobPostingController {

    private final JobPostingRepository jobPostingRepository;
    private final CompanyRepository companyRepository;

    public JobPostingController(JobPostingRepository jobPostingRepository, CompanyRepository companyRepository) {
        this.jobPostingRepository = jobPostingRepository;
        this.companyRepository = companyRepository;
    }

    @GetMapping
    public String listJobs(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        String sanitized = keyword != null ? keyword.trim() : null;
        List<JobPosting> jobPostings = (sanitized == null || sanitized.isEmpty())
            ? jobPostingRepository.findAllByOrderByPostedDateDesc()
            : jobPostingRepository.findByTitleContainingIgnoreCaseOrderByPostedDateDesc(sanitized);
        model.addAttribute("jobPostings", jobPostings);
        model.addAttribute("keyword", sanitized);
        return "jobs/list";
    }

    @GetMapping("/{id}")
    public String viewDetail(@PathVariable Long id, Model model) {
        JobPosting jobPosting = jobPostingRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tin tuyển dụng"));
        model.addAttribute("jobPosting", jobPosting);
        return "jobs/detail";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        JobPosting jobPosting = new JobPosting();
        jobPosting.setCompany(new Company());
        model.addAttribute("jobPosting", jobPosting);
        model.addAttribute("isEdit", false);
        populateReferenceData(model);
        return "jobs/form";
    }

    @PostMapping
    public String createJob(@Valid @ModelAttribute("jobPosting") JobPosting jobPosting,
                            BindingResult bindingResult,
                            Model model) {
        if (bindingResult.hasErrors()) {
            ensureCompanyHolder(jobPosting);
            model.addAttribute("isEdit", false);
            populateReferenceData(model);
            return "jobs/form";
        }

        jobPosting.setCompany(resolveCompany(jobPosting));
        jobPostingRepository.save(jobPosting);
        return "redirect:/jobs";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        JobPosting jobPosting = jobPostingRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tin tuyển dụng"));
        model.addAttribute("jobPosting", jobPosting);
        model.addAttribute("isEdit", true);
        populateReferenceData(model);
        return "jobs/form";
    }

    @PostMapping("/{id}")
    public String updateJob(@PathVariable Long id,
                            @Valid @ModelAttribute("jobPosting") JobPosting jobPosting,
                            BindingResult bindingResult,
                            Model model) {
        JobPosting existing = jobPostingRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tin tuyển dụng"));

        if (bindingResult.hasErrors()) {
            jobPosting.setId(id);
            ensureCompanyHolder(jobPosting);
            model.addAttribute("isEdit", true);
            populateReferenceData(model);
            return "jobs/form";
        }

        existing.setTitle(jobPosting.getTitle());
        existing.setDescription(jobPosting.getDescription());
        existing.setLocation(jobPosting.getLocation());
        existing.setSalary(jobPosting.getSalary());
        existing.setJobType(jobPosting.getJobType());
        existing.setCompany(resolveCompany(jobPosting));
        jobPostingRepository.save(existing);
        return "redirect:/jobs";
    }

    @PostMapping("/{id}/delete")
    public String deleteJob(@PathVariable Long id) {
        if (!jobPostingRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tin tuyển dụng");
        }
        jobPostingRepository.deleteById(id);
        return "redirect:/jobs";
    }

    private void populateReferenceData(Model model) {
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        model.addAttribute("jobTypes", JobType.values());
    }

    private Company resolveCompany(JobPosting jobPosting) {
        if (jobPosting.getCompany() == null || jobPosting.getCompany().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng chọn công ty");
        }
        return companyRepository.findById(jobPosting.getCompany().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Công ty không hợp lệ"));
    }

    private void ensureCompanyHolder(JobPosting jobPosting) {
        if (jobPosting.getCompany() == null) {
            jobPosting.setCompany(new Company());
        }
    }
}
