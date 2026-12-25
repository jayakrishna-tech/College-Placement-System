package com.college.placement.service;

import com.college.placement.dto.CompanyDto;
import com.college.placement.entity.Company;
import java.util.List;

public interface CompanyService {

    List<CompanyDto> getAllCompaniesWithStats();

    List<CompanyDto> getAllCompanies();

    CompanyDto getCompanyById(Integer companyId);

    Company getCompanyEntityById(Integer companyId);

    CompanyDto createCompany(CompanyDto dto);

    CompanyDto updateCompany(Integer companyId, CompanyDto dto);

    void deleteCompany(Integer companyId);

    long countAllCompanies();
}
