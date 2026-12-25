package com.college.placement.controller;

import com.college.placement.dto.PasswordChangeDto;
import com.college.placement.dto.ProfileUpdateDto;
import com.college.placement.entity.User;
import com.college.placement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String profilePage(Authentication authentication, Model model) {
        User user = userService.getRequiredByUsername(authentication.getName());
        model.addAttribute("activePage", "profile");
        model.addAttribute("currentUser", user);
        model.addAttribute("profileForm", new ProfileUpdateDto(user.getFullName(), user.getEmail()));
        model.addAttribute("passwordForm", new PasswordChangeDto());
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(Authentication authentication,
                                @Valid @ModelAttribute("profileForm") ProfileUpdateDto profileForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            User user = userService.getRequiredByUsername(authentication.getName());
            model.addAttribute("activePage", "profile");
            model.addAttribute("currentUser", user);
            model.addAttribute("passwordForm", new PasswordChangeDto());
            return "profile";
        }
        userService.updateProfile(authentication.getName(), profileForm);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(Authentication authentication,
                                 @Valid @ModelAttribute("passwordForm") PasswordChangeDto passwordForm,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            User user = userService.getRequiredByUsername(authentication.getName());
            model.addAttribute("activePage", "profile");
            model.addAttribute("currentUser", user);
            model.addAttribute("profileForm", new ProfileUpdateDto(user.getFullName(), user.getEmail()));
            return "profile";
        }
        userService.changePassword(authentication.getName(), passwordForm);
        redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully.");
        return "redirect:/profile";
    }
}
