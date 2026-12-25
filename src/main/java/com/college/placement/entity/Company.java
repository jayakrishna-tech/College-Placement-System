package com.college.placement.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "companies")
public class Company extends BaseEntity<Integer> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id")
    private Integer companyId;

    @Column(name = "company_name", nullable = false, length = 100)
    private String companyName;

    @Column(name = "job_role", nullable = false, length = 120)
    private String jobRole;

    @Column(name = "min_tenth", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTenth = BigDecimal.ZERO;

    @Column(name = "min_twelfth", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTwelfth = BigDecimal.ZERO;

    @Column(name = "min_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minCgpa = BigDecimal.ZERO;

    @Column(name = "max_active_backlogs", nullable = false)
    private Integer maxActiveBacklogs = 0;

    @Column(name = "criteria_notes", length = 255)
    private String criteriaNotes;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<CompanyDepartment> companyDepartments = new LinkedHashSet<>();

    public Company() {
    }

    public Company(String companyName, String jobRole, BigDecimal minTenth, BigDecimal minTwelfth,
                   BigDecimal minCgpa, Integer maxActiveBacklogs, String criteriaNotes) {
        this.companyName = companyName;
        this.jobRole = jobRole;
        this.minTenth = minTenth != null ? minTenth : BigDecimal.ZERO;
        this.minTwelfth = minTwelfth != null ? minTwelfth : BigDecimal.ZERO;
        this.minCgpa = minCgpa != null ? minCgpa : BigDecimal.ZERO;
        this.maxActiveBacklogs = maxActiveBacklogs != null ? maxActiveBacklogs : 0;
        this.criteriaNotes = criteriaNotes;
    }

    @Override
    public Integer getId() {
        return companyId;
    }

    @Override
    public void setId(Integer id) {
        this.companyId = id;
    }

    @Override
    public String getDisplayLabel() {
        return companyName + " (" + jobRole + ")";
    }

    public Set<Department> getEligibleDepartments() {
        if (companyDepartments == null || companyDepartments.isEmpty()) {
            return Collections.emptySet();
        }
        return companyDepartments.stream()
                .map(CompanyDepartment::getDepartment)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Set<Integer> getEligibleDepartmentIds() {
        if (companyDepartments == null || companyDepartments.isEmpty()) {
            return Collections.emptySet();
        }
        return companyDepartments.stream()
                .map(cd -> cd.getDepartment().getDepartmentId())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public void addEligibleDepartment(Department department) {
        CompanyDepartment link = new CompanyDepartment(this, department);
        companyDepartments.add(link);
    }

    public void replaceEligibleDepartments(Set<Department> departments) {
        companyDepartments.clear();
        if (departments != null) {
            for (Department department : departments) {
                addEligibleDepartment(department);
            }
        }
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public BigDecimal getMinTenth() {
        return minTenth;
    }

    public void setMinTenth(BigDecimal minTenth) {
        this.minTenth = minTenth;
    }

    public BigDecimal getMinTwelfth() {
        return minTwelfth;
    }

    public void setMinTwelfth(BigDecimal minTwelfth) {
        this.minTwelfth = minTwelfth;
    }

    public BigDecimal getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(BigDecimal minCgpa) {
        this.minCgpa = minCgpa;
    }

    public Integer getMaxActiveBacklogs() {
        return maxActiveBacklogs;
    }

    public void setMaxActiveBacklogs(Integer maxActiveBacklogs) {
        this.maxActiveBacklogs = maxActiveBacklogs;
    }

    public String getCriteriaNotes() {
        return criteriaNotes;
    }

    public void setCriteriaNotes(String criteriaNotes) {
        this.criteriaNotes = criteriaNotes;
    }

    public Set<CompanyDepartment> getCompanyDepartments() {
        return companyDepartments;
    }

    public void setCompanyDepartments(Set<CompanyDepartment> companyDepartments) {
        this.companyDepartments = companyDepartments;
    }
}
