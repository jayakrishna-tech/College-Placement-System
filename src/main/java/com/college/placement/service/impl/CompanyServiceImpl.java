package com.college.placement.service.impl;

import com.college.placement.dto.CompanyDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.Department;
import com.college.placement.exception.DuplicateResourceException;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.exception.ValidationException;
import com.college.placement.repository.CompanyDepartmentRepository;
import com.college.placement.repository.CompanyRepository;
import com.college.placement.repository.DepartmentRepository;
import com.college.placement.repository.EligibilityResultRepository;
import com.college.placement.service.CompanyService;
import com.college.placement.service.EligibilityService;
import com.college.placement.util.DtoMapper;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final DepartmentRepository departmentRepository;
    private final CompanyDepartmentRepository companyDepartmentRepository;
    private final EligibilityResultRepository eligibilityResultRepository;
    private final EligibilityService eligibilityService;

    public CompanyServiceImpl(CompanyRepository companyRepository,
                              DepartmentRepository departmentRepository,
                              CompanyDepartmentRepository companyDepartmentRepository,
                              EligibilityResultRepository eligibilityResultRepository,
                              EligibilityService eligibilityService) {
        this.companyRepository = companyRepository;
        this.departmentRepository = departmentRepository;
        this.companyDepartmentRepository = companyDepartmentRepository;
        this.eligibilityResultRepository = eligibilityResultRepository;
        this.eligibilityService = eligibilityService;
    }

    @Override
    public List<CompanyDto> getAllCompaniesWithStats() {
        List<Company> companies = companyRepository.findAllWithDepartments();
        Map<Integer, long[]> statsMap = new HashMap<>();
        for (Object[] row : eligibilityResultRepository.getCompanyWiseStatistics()) {
            Integer companyId = (Integer) row[0];
            long eligible = row[3] != null ? ((Number) row[3]).longValue() : 0L;
            long notEligible = row[4] != null ? ((Number) row[4]).longValue() : 0L;
            statsMap.put(companyId, new long[]{eligible, notEligible});
        }
        return companies.stream().map(company -> {
            CompanyDto dto = DtoMapper.toCompanyDto(company);
            long[] counts = statsMap.getOrDefault(company.getCompanyId(), new long[]{0L, 0L});
            dto.setEligibleCount(counts[0]);
            dto.setNotEligibleCount(counts[1]);
            return dto;
        }).toList();
    }

    @Override
    public List<CompanyDto> getAllCompanies() {
        return companyRepository.findAllWithDepartments().stream()
                .map(DtoMapper::toCompanyDto)
                .toList();
    }

    @Override
    public CompanyDto getCompanyById(Integer companyId) {
        return DtoMapper.toCompanyDto(getCompanyEntityById(companyId));
    }

    @Override
    public Company getCompanyEntityById(Integer companyId) {
        return companyRepository.findByIdWithDepartments(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", companyId));
    }

    @Override
    @Transactional
    public CompanyDto createCompany(CompanyDto dto) {
        validateCompanyData(dto, null);
        Set<Department> departments = resolveDepartments(dto.getEligibleDepartmentIds());

        Company company = new Company(
                dto.getCompanyName().trim(),
                dto.getJobRole().trim(),
                dto.getMinTenth(),
                dto.getMinTwelfth(),
                dto.getMinCgpa(),
                dto.getMaxActiveBacklogs(),
                trimOrNull(dto.getCriteriaNotes())
        );

        Company saved = companyRepository.save(company);
        for (Department dept : departments) {
            saved.addEligibleDepartment(dept);
        }
        saved = companyRepository.saveAndFlush(saved);

        eligibilityService.evaluateAllForCompany(saved.getCompanyId());
        return DtoMapper.toCompanyDto(getCompanyEntityById(saved.getCompanyId()));
    }

    @Override
    @Transactional
    public CompanyDto updateCompany(Integer companyId, CompanyDto dto) {
        Company company = getCompanyEntityById(companyId);
        validateCompanyData(dto, companyId);
        Set<Department> departments = resolveDepartments(dto.getEligibleDepartmentIds());

        company.setCompanyName(dto.getCompanyName().trim());
        company.setJobRole(dto.getJobRole().trim());
        company.setMinTenth(dto.getMinTenth());
        company.setMinTwelfth(dto.getMinTwelfth());
        company.setMinCgpa(dto.getMinCgpa());
        company.setMaxActiveBacklogs(dto.getMaxActiveBacklogs());
        company.setCriteriaNotes(trimOrNull(dto.getCriteriaNotes()));

        // Explicitly replace join rows cleanly to avoid composite-key conflicts
        company.getCompanyDepartments().clear();
        companyRepository.saveAndFlush(company);
        companyDepartmentRepository.deleteByCompanyId(companyId);
        companyDepartmentRepository.flush();

        for (Department dept : departments) {
            company.addEligibleDepartment(dept);
        }
        Company updated = companyRepository.saveAndFlush(company);
        eligibilityService.evaluateAllForCompany(updated.getCompanyId());
        return DtoMapper.toCompanyDto(getCompanyEntityById(updated.getCompanyId()));
    }

    @Override
    @Transactional
    public void deleteCompany(Integer companyId) {
        Company company = getCompanyEntityById(companyId);
        companyRepository.delete(company);
    }

    @Override
    public long countAllCompanies() {
        return companyRepository.count();
    }

    private void validateCompanyData(CompanyDto dto, Integer excludeCompanyId) {
        String name = dto.getCompanyName() != null ? dto.getCompanyName().trim() : "";
        if (name.isEmpty()) {
            throw new ValidationException("Company name is required.");
        }
        if (excludeCompanyId == null) {
            if (companyRepository.existsByCompanyNameIgnoreCase(name)) {
                throw new DuplicateResourceException("Company '" + name + "' already exists.");
            }
        } else if (companyRepository.existsByCompanyNameIgnoreCaseAndCompanyIdNot(name, excludeCompanyId)) {
            throw new DuplicateResourceException("Another company named '" + name + "' already exists.");
        }

        validateRange(dto.getMinTenth(), BigDecimal.ZERO, BigDecimal.valueOf(100), "Minimum 10th percentage");
        validateRange(dto.getMinTwelfth(), BigDecimal.ZERO, BigDecimal.valueOf(100), "Minimum 12th percentage");
        validateRange(dto.getMinCgpa(), BigDecimal.ZERO, BigDecimal.TEN, "Minimum CGPA");
        if (dto.getMaxActiveBacklogs() == null || dto.getMaxActiveBacklogs() < 0) {
            throw new ValidationException("Maximum active backlogs must be 0 or greater.");
        }
        if (dto.getEligibleDepartmentIds() == null || dto.getEligibleDepartmentIds().isEmpty()) {
            throw new ValidationException("Select at least one eligible department for the company.");
        }
    }

    private Set<Department> resolveDepartments(Set<Integer> departmentIds) {
        List<Department> found = departmentRepository.findAllById(departmentIds);
        if (found.size() != departmentIds.size()) {
            throw new ValidationException("One or more selected departments do not exist.");
        }
        return new LinkedHashSet<>(found);
    }

    private void validateRange(BigDecimal value, BigDecimal min, BigDecimal max, String label) {
        if (value == null || value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new ValidationException(label + " must be between " + min + " and " + max + ".");
        }
    }

    private String trimOrNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
