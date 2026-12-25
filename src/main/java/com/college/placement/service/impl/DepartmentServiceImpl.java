package com.college.placement.service.impl;

import com.college.placement.entity.Department;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.repository.DepartmentRepository;
import com.college.placement.service.DepartmentService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    public List<Department> findAll() {
        return departmentRepository.findAllByOrderByDepartmentIdAsc();
    }

    @Override
    public Department findById(Integer departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", departmentId));
    }
}
