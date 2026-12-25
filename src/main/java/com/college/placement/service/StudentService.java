package com.college.placement.service;

import com.college.placement.dto.StudentDto;
import com.college.placement.entity.Student;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    Page<StudentDto> searchStudents(String keyword, Integer departmentId, Short batchYear, Pageable pageable);

    StudentDto getStudentById(Integer studentId);

    Student getStudentEntityById(Integer studentId);

    StudentDto getStudentByRegisterNumber(String registerNumber);

    StudentDto createStudent(StudentDto dto);

    StudentDto updateStudent(Integer studentId, StudentDto dto);

    void deleteStudent(Integer studentId);

    List<Short> getAvailableBatchYears();

    long countAllStudents();
}
