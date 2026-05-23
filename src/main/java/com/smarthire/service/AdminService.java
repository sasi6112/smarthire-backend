package com.smarthire.service;

import com.smarthire.dto.CompanyResponse;
import com.smarthire.entity.Company;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private CompanyRepository companyRepository;

    public List<CompanyResponse> getPendingCompanies() {
        return toList(companyRepository.findByApprovedFalse());
    }

    public List<CompanyResponse> getAllCompanies() {
        return toList(companyRepository.findAll());
    }

    public CompanyResponse approveCompany(Long id) {
        Company company = find(id);
        company.setApproved(true);
        company.setBlocked(false);
        return toResponse(companyRepository.save(company));
    }

    public void rejectCompany(Long id) {
        companyRepository.delete(find(id));
    }

    public CompanyResponse blockCompany(Long id) {
        Company company = find(id);
        company.setBlocked(true);
        return toResponse(companyRepository.save(company));
    }

    public CompanyResponse unblockCompany(Long id) {
        Company company = find(id);
        company.setBlocked(false);
        return toResponse(companyRepository.save(company));
    }

    private Company find(Long id) {
        Optional<Company> optional = companyRepository.findById(id);
        if (optional.isEmpty()) { throw new ResourceNotFoundException("Company not found: " + id); }
        return optional.get();
    }

    private List<CompanyResponse> toList(List<Company> companies) {
        List<CompanyResponse> list = new ArrayList<>();
        for (Company c : companies) { list.add(toResponse(c)); }
        return list;
    }

    private CompanyResponse toResponse(Company company) {
        CompanyResponse r = new CompanyResponse();
        r.setId(company.getId());
        r.setCompanyName(company.getCompanyName());
        r.setEmail(company.getEmail());
        r.setIndustry(company.getIndustry());
        r.setLocation(company.getLocation());
        r.setWebsite(company.getWebsite());
        r.setApproved(company.isApproved());
        r.setBlocked(company.isBlocked());
        return r;
    }
}
