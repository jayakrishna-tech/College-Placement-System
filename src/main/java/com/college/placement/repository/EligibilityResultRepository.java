package com.college.placement.repository;

import com.college.placement.entity.EligibilityResult;
import com.college.placement.entity.EligibilityStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EligibilityResultRepository extends JpaRepository<EligibilityResult, Long> {

    Optional<EligibilityResult> findByStudentStudentIdAndCompanyCompanyId(Integer studentId, Integer companyId);

    List<EligibilityResult> findByCompanyCompanyId(Integer companyId);

    @Query("""
           SELECT er FROM EligibilityResult er
           JOIN FETCH er.student s
           JOIN FETCH s.department d
           JOIN FETCH er.company c
           WHERE s.studentId = :studentId
           ORDER BY c.companyName ASC
           """)
    List<EligibilityResult> findDetailedByStudentId(@Param("studentId") Integer studentId);

    @Query(value = """
           SELECT er FROM EligibilityResult er
           JOIN FETCH er.student s
           JOIN FETCH s.department d
           JOIN FETCH er.company c
           WHERE (:companyId IS NULL OR c.companyId = :companyId)
             AND (:departmentId IS NULL OR d.departmentId = :departmentId)
             AND (:status IS NULL OR er.eligibilityStatus = :status)
             AND (:batchYear IS NULL OR s.batchYear = :batchYear)
             AND (:keyword IS NULL OR :keyword = ''
                  OR LOWER(s.studentName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')))
           """,
           countQuery = """
           SELECT COUNT(er) FROM EligibilityResult er
           JOIN er.student s
           JOIN s.department d
           JOIN er.company c
           WHERE (:companyId IS NULL OR c.companyId = :companyId)
             AND (:departmentId IS NULL OR d.departmentId = :departmentId)
             AND (:status IS NULL OR er.eligibilityStatus = :status)
             AND (:batchYear IS NULL OR s.batchYear = :batchYear)
             AND (:keyword IS NULL OR :keyword = ''
                  OR LOWER(s.studentName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')))
           """)
    Page<EligibilityResult> searchResults(@Param("companyId") Integer companyId,
                                          @Param("departmentId") Integer departmentId,
                                          @Param("status") EligibilityStatus status,
                                          @Param("batchYear") Short batchYear,
                                          @Param("keyword") String keyword,
                                          Pageable pageable);

    @Query("""
           SELECT er FROM EligibilityResult er
           JOIN FETCH er.student s
           JOIN FETCH s.department d
           JOIN FETCH er.company c
           WHERE (:companyId IS NULL OR c.companyId = :companyId)
             AND (:departmentId IS NULL OR d.departmentId = :departmentId)
             AND (:status IS NULL OR er.eligibilityStatus = :status)
             AND (:batchYear IS NULL OR s.batchYear = :batchYear)
             AND (:keyword IS NULL OR :keyword = ''
                  OR LOWER(s.studentName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(c.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')))
           ORDER BY c.companyName ASC, d.departmentCode ASC, s.studentName ASC
           """)
    List<EligibilityResult> findAllMatching(@Param("companyId") Integer companyId,
                                            @Param("departmentId") Integer departmentId,
                                            @Param("status") EligibilityStatus status,
                                            @Param("batchYear") Short batchYear,
                                            @Param("keyword") String keyword);

    long countByEligibilityStatus(EligibilityStatus status);

    @Query("SELECT COUNT(DISTINCT er.student.studentId) FROM EligibilityResult er WHERE er.eligibilityStatus = :status")
    long countDistinctStudentsByStatus(@Param("status") EligibilityStatus status);

    @Query("""
           SELECT c.companyId, c.companyName, c.jobRole,
                  SUM(CASE WHEN er.eligibilityStatus = com.college.placement.entity.EligibilityStatus.ELIGIBLE THEN 1 ELSE 0 END),
                  SUM(CASE WHEN er.eligibilityStatus = com.college.placement.entity.EligibilityStatus.NOT_ELIGIBLE THEN 1 ELSE 0 END)
           FROM Company c
           LEFT JOIN EligibilityResult er ON er.company = c
           GROUP BY c.companyId, c.companyName, c.jobRole
           ORDER BY c.companyId
           """)
    List<Object[]> getCompanyWiseStatistics();

    @Query("""
           SELECT d.departmentId, d.departmentCode, d.departmentName,
                  COUNT(DISTINCT s.studentId),
                  COUNT(DISTINCT CASE WHEN er.eligibilityStatus = com.college.placement.entity.EligibilityStatus.ELIGIBLE THEN s.studentId END)
           FROM Department d
           LEFT JOIN Student s ON s.department = d
           LEFT JOIN EligibilityResult er ON er.student = s
           GROUP BY d.departmentId, d.departmentCode, d.departmentName
           ORDER BY d.departmentId
           """)
    List<Object[]> getDepartmentWiseEligibilityStatistics();

    @Query("""
           SELECT er FROM EligibilityResult er
           JOIN FETCH er.student s
           JOIN FETCH s.department
           JOIN FETCH er.company c
           ORDER BY er.checkedAt DESC, er.resultId DESC
           """)
    List<EligibilityResult> findRecentActivity(Pageable pageable);
}
