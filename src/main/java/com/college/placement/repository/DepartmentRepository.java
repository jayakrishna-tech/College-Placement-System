package com.college.placement.repository;

import com.college.placement.entity.Department;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    Optional<Department> findByDepartmentCodeIgnoreCase(String departmentCode);

    List<Department> findAllByOrderByDepartmentNameAsc();

    List<Department> findAllByOrderByDepartmentIdAsc();
}
