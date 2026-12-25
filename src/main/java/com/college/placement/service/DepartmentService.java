package com.college.placement.service;

import com.college.placement.entity.Department;
import java.util.List;

public interface DepartmentService {

    List<Department> findAll();

    Department findById(Integer departmentId);
}
