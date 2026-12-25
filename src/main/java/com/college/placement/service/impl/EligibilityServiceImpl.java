package com.college.placement.service.impl;

import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.Company;
import com.college.placement.entity.EligibilityResult;
import com.college.placement.entity.EligibilityStatus;
import com.college.placement.entity.Student;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.repository.CompanyRepository;
import com.college.placement.repository.EligibilityResultRepository;
import com.college.placement.repository.StudentRepository;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.strategy.EligibilityEvaluationStrategy;
import com.college.placement.util.DtoMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dynamic, strategy-based eligibility evaluation service.
 * Composes polymorphic EligibilityEvaluationStrategy beans so no company-specific
 * rules are ever hardcoded. Updates existing (student, company) rows instead of
 * creating duplicates.
 */
@Service
@Transactional(readOnly = true)
public class EligibilityServiceImpl implements EligibilityService {

    private static final Logger log = LoggerFactory.getLogger(EligibilityServiceImpl.class);

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final EligibilityResultRepository eligibilityResultRepository;
    private final List<EligibilityEvaluationStrategy> strategies;

    public EligibilityServiceImpl(StudentRepository studentRepository,
                                  CompanyRepository companyRepository,
                                  EligibilityResultRepository eligibilityResultRepository,
                                  List<EligibilityEvaluationStrategy> strategies) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.eligibilityResultRepository = eligibilityResultRepository;
        this.strategies = strategies.stream()
                .sorted(Comparator.comparingInt(EligibilityEvaluationStrategy::getOrder))
                .toList();
    }

    @Override
    @Transactional
    public EligibilityResultDto evaluateAndSave(Integer studentId, Integer companyId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        Company company = companyRepository.findByIdWithDepartments(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", companyId));
        return evaluateAndSave(student, company);
    }

    @Override
    @Transactional
    public EligibilityResultDto evaluateAndSave(Student student, Company company) {
        Set<Integer> eligibleDeptIds = company.getEligibleDepartmentIds();
        EvaluationOutcome outcome = evaluateCriteria(student, company, eligibleDeptIds);

        EligibilityResult result = eligibilityResultRepository
                .findByStudentStudentIdAndCompanyCompanyId(student.getStudentId(), company.getCompanyId())
                .orElseGet(() -> new EligibilityResult(student, company, outcome.status(), outcome.reason(), LocalDateTime.now()));

        result.setStudent(student);
        result.setCompany(company);
        result.setEligibilityStatus(outcome.status());
        result.setRejectionReason(outcome.reason());
        result.setCheckedAt(LocalDateTime.now());

        EligibilityResult saved = eligibilityResultRepository.save(result);
        return DtoMapper.toEligibilityResultDto(saved);
    }

    @Override
    @Transactional
    public int evaluateAllForCompany(Integer companyId) {
        Company company = companyRepository.findByIdWithDepartments(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", companyId));
        List<Student> students = studentRepository.findAllWithDepartment();
        Set<Integer> eligibleDeptIds = company.getEligibleDepartmentIds();

        // Pre-load existing results for this company to update in place (zero duplicates)
        Map<Integer, EligibilityResult> existingByStudentId = new HashMap<>();
        for (EligibilityResult existing : eligibilityResultRepository.findByCompanyCompanyId(companyId)) {
            existingByStudentId.put(existing.getStudent().getStudentId(), existing);
        }

        LocalDateTime now = LocalDateTime.now();
        List<EligibilityResult> toSave = new ArrayList<>(students.size());
        for (Student student : students) {
            EvaluationOutcome outcome = evaluateCriteria(student, company, eligibleDeptIds);
            EligibilityResult result = existingByStudentId.get(student.getStudentId());
            if (result == null) {
                result = new EligibilityResult(student, company, outcome.status(), outcome.reason(), now);
            } else {
                result.setEligibilityStatus(outcome.status());
                result.setRejectionReason(outcome.reason());
                result.setCheckedAt(now);
            }
            toSave.add(result);
        }
        eligibilityResultRepository.saveAll(toSave);
        log.info("Evaluated {} students for company '{}' (id={})", toSave.size(), company.getCompanyName(), companyId);
        return toSave.size();
    }

    @Override
    @Transactional
    public int evaluateStudentForAllCompanies(Integer studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        List<Company> companies = companyRepository.findAllWithDepartments();
        int count = 0;
        for (Company company : companies) {
            evaluateAndSave(student, company);
            count++;
        }
        log.info("Evaluated student '{}' across {} companies", student.getRegisterNumber(), count);
        return count;
    }

    @Override
    @Transactional
    public int evaluateAll() {
        List<Company> companies = companyRepository.findAllWithDepartments();
        int total = 0;
        for (Company company : companies) {
            total += evaluateAllForCompany(company.getCompanyId());
        }
        log.info("Full eligibility recalculation complete: {} records processed across {} companies",
                total, companies.size());
        return total;
    }

    @Override
    public Page<EligibilityResultDto> searchResults(Integer companyId, Integer departmentId,
                                                    EligibilityStatus status, Short batchYear,
                                                    String keyword, Pageable pageable) {
        String cleanKeyword = keyword == null ? null : keyword.trim();
        return eligibilityResultRepository
                .searchResults(companyId, departmentId, status, batchYear, cleanKeyword, pageable)
                .map(DtoMapper::toEligibilityResultDto);
    }

    @Override
    public List<EligibilityResultDto> findAllMatching(Integer companyId, Integer departmentId,
                                                      EligibilityStatus status, Short batchYear,
                                                      String keyword) {
        String cleanKeyword = keyword == null ? null : keyword.trim();
        return eligibilityResultRepository
                .findAllMatching(companyId, departmentId, status, batchYear, cleanKeyword)
                .stream()
                .map(DtoMapper::toEligibilityResultDto)
                .toList();
    }

    @Override
    public List<EligibilityResultDto> getResultsForStudent(Integer studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", studentId);
        }
        return eligibilityResultRepository.findDetailedByStudentId(studentId)
                .stream()
                .map(DtoMapper::toEligibilityResultDto)
                .toList();
    }

    @Override
    @Transactional
    public EligibilityResultDto evaluateOnly(Student student, Company company) {
        Set<Integer> eligibleDeptIds = company.getEligibleDepartmentIds();
        EvaluationOutcome outcome = evaluateCriteria(student, company, eligibleDeptIds);
        return DtoMapper.toEligibilityResultDto(
                new EligibilityResult(student, company, outcome.status(), outcome.reason(), null));
    }

    private EvaluationOutcome evaluateCriteria(Student student, Company company, Set<Integer> eligibleDeptIds) {
        List<String> reasons = new ArrayList<>();
        for (EligibilityEvaluationStrategy strategy : strategies) {
            Optional<String> failure = strategy.evaluate(student, company, eligibleDeptIds);
            failure.ifPresent(reasons::add);
        }
        if (reasons.isEmpty()) {
            return new EvaluationOutcome(EligibilityStatus.ELIGIBLE, null);
        }
        String joined = String.join("; ", reasons);
        if (joined.length() > 500) {
            joined = joined.substring(0, 497) + "...";
        }
        return new EvaluationOutcome(EligibilityStatus.NOT_ELIGIBLE, joined);
    }

    private record EvaluationOutcome(EligibilityStatus status, String reason) {
    }
}
