package com.college.placement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "eligibility_results",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_student_company",
        columnNames = {"student_id", "company_id"}
    )
)
public class EligibilityResult extends BaseEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private Long resultId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Convert(converter = EligibilityStatusConverter.class)
    @Column(name = "eligibility_status", nullable = false, length = 20)
    private EligibilityStatus eligibilityStatus;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    public EligibilityResult() {
    }

    public EligibilityResult(Student student, Company company, EligibilityStatus eligibilityStatus,
                             String rejectionReason, LocalDateTime checkedAt) {
        this.student = student;
        this.company = company;
        this.eligibilityStatus = eligibilityStatus;
        this.rejectionReason = rejectionReason;
        this.checkedAt = checkedAt != null ? checkedAt : LocalDateTime.now();
    }

    @PrePersist
    protected void onPersist() {
        if (this.checkedAt == null) {
            this.checkedAt = LocalDateTime.now();
        }
    }

    @Override
    public Long getId() {
        return resultId;
    }

    @Override
    public void setId(Long id) {
        this.resultId = id;
    }

    @Override
    public String getDisplayLabel() {
        return (student != null ? student.getRegisterNumber() : "?")
                + " -> " + (company != null ? company.getCompanyName() : "?")
                + " [" + eligibilityStatus + "]";
    }

    public Long getResultId() {
        return resultId;
    }

    public void setResultId(Long resultId) {
        this.resultId = resultId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public EligibilityStatus getEligibilityStatus() {
        return eligibilityStatus;
    }

    public void setEligibilityStatus(EligibilityStatus eligibilityStatus) {
        this.eligibilityStatus = eligibilityStatus;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }
}
