package com.college.placement.repository;

import com.college.placement.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    Optional<Student> findByRegisterNumberIgnoreCase(String registerNumber);

    Optional<Student> findByEmailIgnoreCase(String email);

    boolean existsByRegisterNumberIgnoreCase(String registerNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRegisterNumberIgnoreCaseAndStudentIdNot(String registerNumber, Integer studentId);

    boolean existsByEmailIgnoreCaseAndStudentIdNot(String email, Integer studentId);

    @Query("""
           SELECT s FROM Student s
           JOIN FETCH s.department d
           WHERE (:keyword IS NULL OR :keyword = ''
                  OR LOWER(s.studentName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
             AND (:departmentId IS NULL OR d.departmentId = :departmentId)
             AND (:batchYear IS NULL OR s.batchYear = :batchYear)
           """)
    Page<Student> searchStudents(@Param("keyword") String keyword,
                                 @Param("departmentId") Integer departmentId,
                                 @Param("batchYear") Short batchYear,
                                 Pageable pageable);

    @Query("SELECT DISTINCT s.batchYear FROM Student s ORDER BY s.batchYear DESC")
    List<Short> findDistinctBatchYears();

    @Query("""
           SELECT d.departmentId, d.departmentCode, d.departmentName, COUNT(s.studentId)
           FROM Department d
           LEFT JOIN Student s ON s.department = d
           GROUP BY d.departmentId, d.departmentCode, d.departmentName
           ORDER BY d.departmentId
           """)
    List<Object[]> countStudentsByDepartment();

    @Query("SELECT s FROM Student s JOIN FETCH s.department ORDER BY s.studentId")
    List<Student> findAllWithDepartment();
}
