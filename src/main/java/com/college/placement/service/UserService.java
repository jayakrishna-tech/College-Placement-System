package com.college.placement.service;

import com.college.placement.dto.PasswordChangeDto;
import com.college.placement.dto.ProfileUpdateDto;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import java.util.Optional;

public interface UserService {

    Optional<User> findByUsername(String username);

    User getRequiredByUsername(String username);

    User provisionStudentUser(Student student, String rawPassword);

    void updateProfile(String username, ProfileUpdateDto dto);

    void changePassword(String username, PasswordChangeDto dto);
}
