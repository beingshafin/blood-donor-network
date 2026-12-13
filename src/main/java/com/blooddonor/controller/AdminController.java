package com.blooddonor.controller;

import com.blooddonor.entity.Hospital;
import com.blooddonor.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles all pages and actions for a logged-in Admin under "/admin".
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService admin;
    public AdminController(AdminService admin) { this.admin = admin; }

    // Shows system statistics, donor counts per blood group, and the hospital verification list
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("hospitals", admin.allHospitals());
        model.addAttribute("donorStats", admin.donorCountPerBloodGroup());
        model.addAttribute("openRequests", admin.openRequests());
        model.addAttribute("fulfilledRequests", admin.fulfilledRequests());
        return "admin/dashboard";
    }

    // Verifies or unverifies a hospital so it can (or cannot) post blood requests
    @PostMapping("/hospitals/{id}/toggle-verified")
    public String toggleVerified(@PathVariable Long id, RedirectAttributes flash) {
        Hospital hospital = admin.toggleVerified(id);
        flash.addFlashAttribute("success", hospital.getHospitalName()
                + (hospital.isVerified() ? " is now verified." : " is now unverified."));
        return "redirect:/admin/dashboard";
    }

    // Lists all registered users (donors, hospitals, admins)
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", admin.allUsers());
        return "admin/users";
    }

    // Lists all blood requests across all hospitals
    @GetMapping("/requests")
    public String requests(Model model) {
        model.addAttribute("requests", admin.allRequests());
        return "admin/requests";
    }
}
