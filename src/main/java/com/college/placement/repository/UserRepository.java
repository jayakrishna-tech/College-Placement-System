package com.college.placement.repository;

import com.college.placement.entity.Role;
import com.college.placement.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsernameIgnoreCase(String username);

    Optional<User> findByStudentStudentId(Integer studentId);

    boolean existsByUsernameIgnoreCase(String username);

    long countByRole(Role role);
}
