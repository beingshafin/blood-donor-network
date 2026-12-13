package com.blooddonor.controller;

import com.blooddonor.dto.DonorRegistrationForm;
import com.blooddonor.dto.HospitalRegistrationForm;
import com.blooddonor.entity.BloodGroup;
import com.blooddonor.entity.District;
import com.blooddonor.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles new user registration for both Donors and Hospitals under "/register".
 */
@Controller
@RequestMapping("/register")
public class AuthController {

    private final RegistrationService registration;
    public AuthController(RegistrationService registration) { this.registration = registration; }

    // Opens the empty donor registration form with blood groups and districts dropdowns
    @GetMapping("/donor")
    public String donorForm(Model model) {
        model.addAttribute("form", new DonorRegistrationForm());
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("districts", District.values());
        return "register-donor";
    }

    // Validates donor form input, checks duplicate email, saves donor, and redirects to login
    @PostMapping("/donor")
    public String registerDonor(@Valid @ModelAttribute("form") DonorRegistrationForm form,
                                BindingResult result, Model model, RedirectAttributes flash) {
        if (registration.emailTaken(form.getEmail())) {
            result.rejectValue("email", "duplicate", "This email is already registered");
        }
        if (result.hasErrors()) {
            model.addAttribute("bloodGroups", BloodGroup.values());
            model.addAttribute("districts", District.values());
            return "register-donor";
        }
        registration.registerDonor(form);
        flash.addFlashAttribute("success", "Donor account created. Please log in.");
        return "redirect:/login";
    }

    // Opens the empty hospital registration form with districts dropdown
    @GetMapping("/hospital")
    public String hospitalForm(Model model) {
        model.addAttribute("form", new HospitalRegistrationForm());
        model.addAttribute("districts", District.values());
        return "register-hospital";
    }

    // Validates hospital form input, checks duplicate email, saves hospital (unverified), and redirects to login
    @PostMapping("/hospital")
    public String registerHospital(@Valid @ModelAttribute("form") HospitalRegistrationForm form,
                                   BindingResult result, Model model, RedirectAttributes flash) {
        if (registration.emailTaken(form.getEmail())) {
            result.rejectValue("email", "duplicate", "This email is already registered");
        }
        if (result.hasErrors()) {
            model.addAttribute("districts", District.values());
            return "register-hospital";
        }
        registration.registerHospital(form);
        flash.addFlashAttribute("success",
                "Hospital account created. An admin must verify it before you can post requests.");
        return "redirect:/login";
    }
}
