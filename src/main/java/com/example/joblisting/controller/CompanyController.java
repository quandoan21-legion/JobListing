package com.example.joblisting.controller;

import com.example.joblisting.model.Company;
import com.example.joblisting.repository.CompanyRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/companies")
public class CompanyController {

    private final CompanyRepository companyRepository;

    public CompanyController(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @GetMapping
    public String listCompanies(Model model) {
        model.addAttribute("companies", companyRepository.findAllByOrderByNameAsc());
        return "companies/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("company", new Company());
        model.addAttribute("isEdit", false);
        return "companies/form";
    }

    @PostMapping
    public String createCompany(@Valid @ModelAttribute("company") Company company,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "companies/form";
        }
        companyRepository.save(company);
        return "redirect:/companies";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Company company = companyRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy công ty"));
        model.addAttribute("company", company);
        model.addAttribute("isEdit", true);
        return "companies/form";
    }

    @PostMapping("/{id}")
    public String updateCompany(@PathVariable Long id,
                                @Valid @ModelAttribute("company") Company company,
                                BindingResult bindingResult,
                                Model model) {
        Company existing = companyRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy công ty"));

        if (bindingResult.hasErrors()) {
            company.setId(id);
            model.addAttribute("isEdit", true);
            return "companies/form";
        }

        existing.setName(company.getName());
        existing.setAddress(company.getAddress());
        existing.setWebsite(company.getWebsite());
        existing.setEmail(company.getEmail());
        companyRepository.save(existing);
        return "redirect:/companies";
    }

    @PostMapping("/{id}/delete")
    public String deleteCompany(@PathVariable Long id) {
        if (!companyRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy công ty");
        }
        companyRepository.deleteById(id);
        return "redirect:/companies";
    }
}
