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

@Controller
@RequestMapping("/register")
public class AuthController {

    private final RegistrationService registration;
    public AuthController(RegistrationService registration) { this.registration = registration; }

    @GetMapping("/donor")
    public String donorForm(Model model) {
        model.addAttribute("form", new DonorRegistrationForm());
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("districts", District.values());
        return "register-donor";
    }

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

    @GetMapping("/hospital")
    public String hospitalForm(Model model) {
        model.addAttribute("form", new HospitalRegistrationForm());
        model.addAttribute("districts", District.values());
        return "register-hospital";
    }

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
