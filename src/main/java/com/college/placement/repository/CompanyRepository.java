package com.college.placement.repository;

import com.college.placement.entity.Company;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompanyRepository extends JpaRepository<Company, Integer> {

    @Query("SELECT DISTINCT c FROM Company c LEFT JOIN FETCH c.companyDepartments cd LEFT JOIN FETCH cd.department ORDER BY c.companyId")
    List<Company> findAllWithDepartments();

    @Query("SELECT DISTINCT c FROM Company c LEFT JOIN FETCH c.companyDepartments cd LEFT JOIN FETCH cd.department WHERE c.companyId = :companyId")
    Optional<Company> findByIdWithDepartments(@Param("companyId") Integer companyId);

    Optional<Company> findByCompanyNameIgnoreCase(String companyName);

    boolean existsByCompanyNameIgnoreCase(String companyName);

    boolean existsByCompanyNameIgnoreCaseAndCompanyIdNot(String companyName, Integer companyId);
}
