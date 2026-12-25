package com.college.placement.controller;

import com.college.placement.dto.StudentDto;
import com.college.placement.service.DepartmentService;
import com.college.placement.service.EligibilityService;
import com.college.placement.service.StudentService;
import jakarta.validation.Valid;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/students")
public class StudentManagementController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "studentId", "registerNumber", "studentName", "batchYear",
            "tenthPercentage", "twelfthPercentage", "cgpa", "activeBacklogs"
    );

    private final StudentService studentService;
    private final DepartmentService departmentService;
    private final EligibilityService eligibilityService;

    public StudentManagementController(StudentService studentService,
                                     DepartmentService departmentService,
                                     EligibilityService eligibilityService) {
        this.studentService = studentService;
        this.departmentService = departmentService;
        this.eligibilityService = eligibilityService;
    }

    @GetMapping
    public String listStudents(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Integer departmentId,
                               @RequestParam(required = false) Short batchYear,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size,
                               @RequestParam(defaultValue = "studentId") String sortBy,
                               @RequestParam(defaultValue = "asc") String sortDir,
                               Model model) {
        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "studentId";
        int safeSize = Math.max(5, Math.min(size, 100));
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(safeSort).descending() : Sort.by(safeSort).ascending();
        Pageable pageable = PageRequest.of(Math.max(0, page), safeSize, sort);

        Page<StudentDto> studentPage = studentService.searchStudents(keyword, departmentId, batchYear, pageable);
        model.addAttribute("activePage", "students");
        model.addAttribute("studentPage", studentPage);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("batchYears", studentService.getAvailableBatchYears());
        model.addAttribute("keyword", keyword);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("batchYear", batchYear);
        model.addAttribute("size", safeSize);
        model.addAttribute("sortBy", safeSort);
        model.addAttribute("sortDir", sortDir);
        return "admin/students";
    }

    @GetMapping("/new")
    public String newStudentForm(Model model) {
        StudentDto dto = new StudentDto();
        dto.setBatchYear((short) 2027);
        dto.setActiveBacklogs(0);
        model.addAttribute("activePage", "students");
        model.addAttribute("student", dto);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("isEdit", false);
        return "admin/student-form";
    }

    @PostMapping
    public String createStudent(@Valid @ModelAttribute("student") StudentDto studentDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "students");
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("isEdit", false);
            return "admin/student-form";
        }
        StudentDto created = studentService.createStudent(studentDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Student " + created.getRegisterNumber() + " (" + created.getStudentName()
                        + ") added and evaluated against all companies.");
        return "redirect:/admin/students";
    }

    @GetMapping("/{id}")
    public String viewStudent(@PathVariable Integer id, Model model) {
        model.addAttribute("activePage", "students");
        model.addAttribute("student", studentService.getStudentById(id));
        model.addAttribute("results", eligibilityService.getResultsForStudent(id));
        return "admin/student-detail";
    }

    @GetMapping("/{id}/edit")
    public String editStudentForm(@PathVariable Integer id, Model model) {
        model.addAttribute("activePage", "students");
        model.addAttribute("student", studentService.getStudentById(id));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("isEdit", true);
        return "admin/student-form";
    }

    @PostMapping("/{id}")
    public String updateStudent(@PathVariable Integer id,
                                @Valid @ModelAttribute("student") StudentDto studentDto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            studentDto.setStudentId(id);
            model.addAttribute("activePage", "students");
            model.addAttribute("departments", departmentService.findAll());
            model.addAttribute("isEdit", true);
            return "admin/student-form";
        }
        StudentDto updated = studentService.updateStudent(id, studentDto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Student " + updated.getRegisterNumber() + " updated and eligibility recalculated.");
        return "redirect:/admin/students/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        studentService.deleteStudent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Student record deleted successfully.");
        return "redirect:/admin/students";
    }

    @GetMapping("/bulk-upload")
    public String bulkUploadForm(Model model) {
        model.addAttribute("activePage", "students");
        model.addAttribute("departments", departmentService.findAll());
        return "admin/student-bulk-upload";
    }

    @PostMapping("/bulk-upload")
    public String bulkUpload(@RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        if (file == null || file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a CSV file to upload.");
            return "redirect:/admin/students/bulk-upload";
        }

        List<String> errors = new ArrayList<>();
        int imported = 0;
        int lineNo = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) {
                    continue;
                }
                if (header) {
                    header = false;
                    continue;
                }
                try {
                    String[] cols = line.split(",", -1);
                    if (cols.length < 9) {
                        errors.add("Line " + lineNo + ": not enough columns (expected 9, found " + cols.length + ")");
                        continue;
                    }
                    StudentDto dto = new StudentDto();
                    dto.setRegisterNumber(cols[0].trim());
                    dto.setStudentName(cols[1].trim());
                    dto.setEmail(cols[2].trim().isEmpty() ? null : cols[2].trim());
                    dto.setDepartmentId(Integer.parseInt(cols[3].trim()));
                    dto.setBatchYear(Short.parseShort(cols[4].trim()));
                    dto.setTenthPercentage(new BigDecimal(cols[5].trim()));
                    dto.setTwelfthPercentage(new BigDecimal(cols[6].trim()));
                    dto.setCgpa(new BigDecimal(cols[7].trim()));
                    dto.setActiveBacklogs(Integer.parseInt(cols[8].trim()));

                    studentService.createStudent(dto);
                    imported++;
                } catch (Exception ex) {
                    errors.add("Line " + lineNo + ": " + ex.getMessage());
                }
            }
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to read file: " + ex.getMessage());
            return "redirect:/admin/students/bulk-upload";
        }

        if (imported > 0) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Bulk upload complete: " + imported + " student(s) imported and evaluated against all companies.");
        }
        if (!errors.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Some rows failed: " + String.join("; ", errors));
        }
        return "redirect:/admin/students";
    }
}
