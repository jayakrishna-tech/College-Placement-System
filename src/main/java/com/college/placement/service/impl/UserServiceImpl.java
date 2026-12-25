package com.college.placement.service.impl;

import com.college.placement.dto.PasswordChangeDto;
import com.college.placement.dto.ProfileUpdateDto;
import com.college.placement.entity.Role;
import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import com.college.placement.exception.ResourceNotFoundException;
import com.college.placement.exception.ValidationException;
import com.college.placement.repository.UserRepository;
import com.college.placement.service.UserService;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username);
    }

    @Override
    public User getRequiredByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
    }

    @Override
    @Transactional
    public User provisionStudentUser(Student student, String rawPassword) {
        return userRepository.findByStudentStudentId(student.getStudentId())
                .orElseGet(() -> userRepository.save(new User(
                        student.getRegisterNumber(),
                        passwordEncoder.encode(rawPassword),
                        student.getStudentName(),
                        student.getEmail(),
                        Role.STUDENT,
                        student,
                        true
                )));
    }

    @Override
    @Transactional
    public void updateProfile(String username, ProfileUpdateDto dto) {
        User user = getRequiredByUsername(username);
        user.setFullName(dto.getFullName().trim());
        user.setEmail(dto.getEmail() != null && !dto.getEmail().isBlank() ? dto.getEmail().trim().toLowerCase() : null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(String username, PasswordChangeDto dto) {
        User user = getRequiredByUsername(username);
        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new ValidationException("New password and confirmation do not match.");
        }
        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }
}
