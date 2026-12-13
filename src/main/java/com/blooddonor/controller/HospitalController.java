package com.blooddonor.controller;

import com.blooddonor.dto.BloodRequestForm;
import com.blooddonor.entity.*;
import com.blooddonor.service.CurrentUserService;
import com.blooddonor.service.DonorMatchingService;
import com.blooddonor.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

/**
 * Handles all pages and actions for a logged-in Hospital under "/hospital".
 */
@Controller
@RequestMapping("/hospital")
public class HospitalController {

    private final CurrentUserService currentUser;
    private final RequestService requestService;
    private final DonorMatchingService matching;

    public HospitalController(CurrentUserService currentUser, RequestService requestService,
                              DonorMatchingService matching) {
        this.currentUser = currentUser; this.requestService = requestService; this.matching = matching;
    }

    // Shows the hospital dashboard with verification status and all posted blood requests
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Hospital hospital = currentUser.currentHospital(auth);
        model.addAttribute("hospital", hospital);
        model.addAttribute("requests", requestService.requestsOf(hospital));
        return "hospital/dashboard";
    }

    // Opens the form to post a new blood request
    @GetMapping("/requests/new")
    public String newRequest(Authentication auth, Model model) {
        Hospital hospital = currentUser.currentHospital(auth);
        BloodRequestForm form = new BloodRequestForm();
        form.setDistrict(hospital.getDistrict());
        model.addAttribute("hospital", hospital);
        model.addAttribute("form", form);
        addFormOptions(model);
        return "hospital/new-request";
    }

    // Validates and saves a new blood request, then redirects to its match details page
    @PostMapping("/requests")
    public String createRequest(@Valid @ModelAttribute("form") BloodRequestForm form,
                                BindingResult result, Authentication auth,
                                Model model, RedirectAttributes flash) {
        Hospital hospital = currentUser.currentHospital(auth);
        if (result.hasErrors()) {
            model.addAttribute("hospital", hospital);
            addFormOptions(model);
            return "hospital/new-request";
        }
        BloodRequest created = requestService.createRequest(hospital, form);
        flash.addFlashAttribute("success", "Blood request posted.");
        return "redirect:/hospital/requests/" + created.getId();
    }

    // Shows exact matches, compatible donors, and donors who responded for a specific request
    @GetMapping("/requests/{id}")
    public String requestDetail(@PathVariable Long id,
                                @RequestParam(defaultValue = "false") boolean showOtherDistricts,
                                Authentication auth, Model model) {
        Hospital hospital = currentUser.currentHospital(auth);
        BloodRequest request = requestService.ownRequest(hospital, id);
        DonorMatchingService.MatchResult matches = matching.findMatches(request, showOtherDistricts);
        model.addAttribute("hospital", hospital);
        model.addAttribute("request", request);
        model.addAttribute("showOtherDistricts", showOtherDistricts);
        model.addAttribute("exactMatches", matches.exactMatches());
        model.addAttribute("compatibleDonors", matches.compatibleDonors());
        model.addAttribute("responses", requestService.responsesOf(request));
        return "hospital/request-detail";
    }

    // Marks the request as FULFILLED and records donations for the selected donors
    @PostMapping("/requests/{id}/fulfil")
    public String fulfil(@PathVariable Long id,
                         @RequestParam(required = false) List<Long> donorIds,
                         Authentication auth, RedirectAttributes flash) {
        Hospital hospital = currentUser.currentHospital(auth);
        requestService.fulfil(hospital, id, donorIds);
        flash.addFlashAttribute("success", "Request marked as fulfilled. Thank you!");
        return "redirect:/hospital/dashboard";
    }

    // Cancels an open blood request
    @PostMapping("/requests/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        Hospital hospital = currentUser.currentHospital(auth);
        requestService.cancel(hospital, id);
        flash.addFlashAttribute("success", "Request cancelled.");
        return "redirect:/hospital/dashboard";
    }

    private void addFormOptions(Model model) {
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("districts", District.values());
        model.addAttribute("urgencies", Urgency.values());
    }
}
