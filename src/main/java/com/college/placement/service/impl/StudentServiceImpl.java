package com.college.placement.service.impl;

import com.college.placement.dto.StudentDto;
import com.college.placement.entity.Department;
import com.college.placement.entity.Student;
import com.college.placement.exception.DuplicateResourceException;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.exception.ValidationException;
import com.college.placement.repository.StudentRepository;
import com.college.placement.service.DepartmentService;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.StudentService;
import com.college.placement.service.UserService;
import com.college.placement.util.DtoMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentService departmentService;
    private final EligibilityService eligibilityService;
    private final UserService userService;
    private final String defaultStudentPassword;
    private final boolean autoProvisionUser;

    public StudentServiceImpl(StudentRepository studentRepository,
                              DepartmentService departmentService,
                              EligibilityService eligibilityService,
                              UserService userService,
                              @Value("${app.security.student.default-password:Student@123}") String defaultStudentPassword,
                              @Value("${app.security.student.auto-provision:true}") boolean autoProvisionUser) {
        this.studentRepository = studentRepository;
        this.departmentService = departmentService;
        this.eligibilityService = eligibilityService;
        this.userService = userService;
        this.defaultStudentPassword = defaultStudentPassword;
        this.autoProvisionUser = autoProvisionUser;
    }

    @Override
    public Page<StudentDto> searchStudents(String keyword, Integer departmentId, Short batchYear, Pageable pageable) {
        String cleanKeyword = keyword == null ? null : keyword.trim();
        return studentRepository.searchStudents(cleanKeyword, departmentId, batchYear, pageable)
                .map(DtoMapper::toStudentDto);
    }

    @Override
    public StudentDto getStudentById(Integer studentId) {
        return DtoMapper.toStudentDto(getStudentEntityById(studentId));
    }

    @Override
    public Student getStudentEntityById(Integer studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
    }

    @Override
    public StudentDto getStudentByRegisterNumber(String registerNumber) {
        Student student = studentRepository.findByRegisterNumberIgnoreCase(registerNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Student", registerNumber));
        return DtoMapper.toStudentDto(student);
    }

    @Override
    @Transactional
    public StudentDto createStudent(StudentDto dto) {
        validateStudentData(dto, null);
        Department department = departmentService.findById(dto.getDepartmentId());

        Student student = new Student(
                dto.getRegisterNumber().trim().toUpperCase(),
                dto.getStudentName().trim(),
                normalizeEmail(dto.getEmail()),
                department,
                dto.getBatchYear(),
                dto.getTenthPercentage(),
                dto.getTwelfthPercentage(),
                dto.getCgpa(),
                dto.getActiveBacklogs()
        );

        Student saved = studentRepository.save(student);
        if (autoProvisionUser) {
            userService.provisionStudentUser(saved, defaultStudentPassword);
        }
        eligibilityService.evaluateStudentForAllCompanies(saved.getStudentId());
        return DtoMapper.toStudentDto(saved);
    }

    @Override
    @Transactional
    public StudentDto updateStudent(Integer studentId, StudentDto dto) {
        Student student = getStudentEntityById(studentId);
        validateStudentData(dto, studentId);
        Department department = departmentService.findById(dto.getDepartmentId());

        student.setRegisterNumber(dto.getRegisterNumber().trim().toUpperCase());
        student.setStudentName(dto.getStudentName().trim());
        student.setEmail(normalizeEmail(dto.getEmail()));
        student.setDepartment(department);
        student.setBatchYear(dto.getBatchYear());
        student.setTenthPercentage(dto.getTenthPercentage());
        student.setTwelfthPercentage(dto.getTwelfthPercentage());
        student.setCgpa(dto.getCgpa());
        student.setActiveBacklogs(dto.getActiveBacklogs());

        Student updated = studentRepository.save(student);
        eligibilityService.evaluateStudentForAllCompanies(updated.getStudentId());
        return DtoMapper.toStudentDto(updated);
    }

    @Override
    @Transactional
    public void deleteStudent(Integer studentId) {
        Student student = getStudentEntityById(studentId);
        studentRepository.delete(student);
    }

    @Override
    public List<Short> getAvailableBatchYears() {
        return studentRepository.findDistinctBatchYears();
    }

    @Override
    public long countAllStudents() {
        return studentRepository.count();
    }

    private void validateStudentData(StudentDto dto, Integer excludeStudentId) {
        String regNo = dto.getRegisterNumber() != null ? dto.getRegisterNumber().trim() : "";
        if (regNo.isEmpty()) {
            throw new ValidationException("Register number cannot be empty.");
        }
        if (excludeStudentId == null) {
            if (studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
                throw new DuplicateResourceException("A student with register number '" + regNo + "' already exists.");
            }
        } else if (studentRepository.existsByRegisterNumberIgnoreCaseAndStudentIdNot(regNo, excludeStudentId)) {
            throw new DuplicateResourceException("Another student with register number '" + regNo + "' already exists.");
        }

        String email = normalizeEmail(dto.getEmail());
        if (email != null) {
            if (excludeStudentId == null) {
                if (studentRepository.existsByEmailIgnoreCase(email)) {
                    throw new DuplicateResourceException("A student with email '" + email + "' already exists.");
                }
            } else if (studentRepository.existsByEmailIgnoreCaseAndStudentIdNot(email, excludeStudentId)) {
                throw new DuplicateResourceException("Another student with email '" + email + "' already exists.");
            }
        }

        validateRange(dto.getTenthPercentage(), BigDecimal.ZERO, BigDecimal.valueOf(100), "10th percentage");
        validateRange(dto.getTwelfthPercentage(), BigDecimal.ZERO, BigDecimal.valueOf(100), "12th percentage");
        validateRange(dto.getCgpa(), BigDecimal.ZERO, BigDecimal.TEN, "CGPA");
        if (dto.getActiveBacklogs() == null || dto.getActiveBacklogs() < 0) {
            throw new ValidationException("Active backlogs must be 0 or greater.");
        }
    }

    private void validateRange(BigDecimal value, BigDecimal min, BigDecimal max, String fieldName) {
        if (value == null || value.compareTo(min) < 0 || value.compareTo(max) > 0) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + ".");
        }
    }

    private String normalizeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return email.trim().toLowerCase();
    }
}
