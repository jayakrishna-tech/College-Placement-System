package com.college.placement.service.impl;

import com.college.placement.dto.CompanyStatDto;
import com.college.placement.dto.DashboardStatsDto;
import com.college.placement.dto.DepartmentStatDto;
import com.college.placement.dto.EligibilityResultDto;
import com.college.placement.entity.EligibilityStatus;
import com.college.placement.repository.CompanyRepository;
import com.college.placement.repository.EligibilityResultRepository;
import com.college.placement.repository.StudentRepository;
import com.college.placement.service.DashboardService;
import com.college.placement.util.DtoMapper;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final EligibilityResultRepository eligibilityResultRepository;

    public DashboardServiceImpl(StudentRepository studentRepository,
                                CompanyRepository companyRepository,
                                EligibilityResultRepository eligibilityResultRepository) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.eligibilityResultRepository = eligibilityResultRepository;
    }

    @Override
    public DashboardStatsDto getAdminDashboardStats() {
        DashboardStatsDto stats = new DashboardStatsDto();
        long totalStudents = studentRepository.count();
        long eligibleDistinct = eligibilityResultRepository.countDistinctStudentsByStatus(EligibilityStatus.ELIGIBLE);
        long eligibleEvals = eligibilityResultRepository.countByEligibilityStatus(EligibilityStatus.ELIGIBLE);
        long notEligibleEvals = eligibilityResultRepository.countByEligibilityStatus(EligibilityStatus.NOT_ELIGIBLE);

        stats.setTotalStudents(totalStudents);
        stats.setEligibleStudentsDistinct(eligibleDistinct);
        stats.setNotEligibleStudentsDistinct(Math.max(0, totalStudents - eligibleDistinct));
        stats.setTotalCompanies(companyRepository.count());
        stats.setTotalEligibleEvaluations(eligibleEvals);
        stats.setTotalNotEligibleEvaluations(notEligibleEvals);
        stats.setTotalEvaluations(eligibleEvals + notEligibleEvals);

        List<DepartmentStatDto> deptStats = eligibilityResultRepository.getDepartmentWiseEligibilityStatistics()
                .stream()
                .map(row -> new DepartmentStatDto(
                        (Integer) row[0],
                        (String) row[1],
                        (String) row[2],
                        row[3] != null ? ((Number) row[3]).longValue() : 0L,
                        row[4] != null ? ((Number) row[4]).longValue() : 0L
                ))
                .toList();
        stats.setDepartmentStats(deptStats);

        List<CompanyStatDto> companyStats = eligibilityResultRepository.getCompanyWiseStatistics()
                .stream()
                .map(row -> new CompanyStatDto(
                        (Integer) row[0],
                        (String) row[1],
                        (String) row[2],
                        row[3] != null ? ((Number) row[3]).longValue() : 0L,
                        row[4] != null ? ((Number) row[4]).longValue() : 0L
                ))
                .toList();
        stats.setCompanyStats(companyStats);

        List<EligibilityResultDto> recent = eligibilityResultRepository
                .findRecentActivity(PageRequest.of(0, 10))
                .stream()
                .map(DtoMapper::toEligibilityResultDto)
                .toList();
        stats.setRecentActivity(recent);

        return stats;
    }
}
