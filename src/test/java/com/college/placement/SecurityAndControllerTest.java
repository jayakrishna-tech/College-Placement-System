package com.college.placement;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.college.placement.entity.User;
import com.college.placement.repository.UserRepository;
import com.college.placement.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAndControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void unauthenticatedRequestsRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void adminLoginRedirectsToAdminDashboardAndGrantsAccess() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "admin")
                        .param("password", "Admin@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));

        User admin = userRepository.findByUsernameIgnoreCase("admin").orElseThrow();
        CustomUserDetails adminDetails = new CustomUserDetails(admin);

        mockMvc.perform(get("/admin/dashboard").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));

        mockMvc.perform(get("/admin/students").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/students"));

        mockMvc.perform(get("/admin/companies").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/companies"));

        mockMvc.perform(get("/admin/eligibility").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/eligibility"));

        mockMvc.perform(get("/admin/eligibility/eligible").with(user(adminDetails)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/eligibility/not-eligible").with(user(adminDetails)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/eligibility/by-company").with(user(adminDetails)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/eligibility/by-department").with(user(adminDetails)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/reports").with(user(adminDetails)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/reports/pdf/placement").with(user(adminDetails)))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
    }

    @Test
    void studentCannotAccessAdminOrReportRoutesAndSeesOwnPortal() throws Exception {
        User studentUser = userRepository.findByUsernameIgnoreCase("COL20270001").orElseThrow();
        CustomUserDetails studentDetails = new CustomUserDetails(studentUser);

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "COL20270001")
                        .param("password", "Student@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"));

        mockMvc.perform(get("/student/dashboard").with(user(studentDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("student/dashboard"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("COL20270001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pranav R")));

        mockMvc.perform(get("/admin/dashboard").with(user(studentDetails)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/students").with(user(studentDetails)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/reports/excel/eligible").with(user(studentDetails)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/profile").with(user(studentDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"));
    }
}
