package com.college.placement.repository;

import com.college.placement.entity.CompanyDepartment;
import com.college.placement.entity.CompanyDepartmentId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompanyDepartmentRepository extends JpaRepository<CompanyDepartment, CompanyDepartmentId> {

    List<CompanyDepartment> findByCompanyCompanyId(Integer companyId);

    @Modifying
    @Query("DELETE FROM CompanyDepartment cd WHERE cd.company.companyId = :companyId")
    void deleteByCompanyId(@Param("companyId") Integer companyId);
}
