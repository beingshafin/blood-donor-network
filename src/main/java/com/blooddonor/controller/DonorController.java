package com.blooddonor.controller;

import com.blooddonor.dto.DonorProfileForm;
import com.blooddonor.entity.*;
import com.blooddonor.repository.DonationRepository;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.service.CurrentUserService;
import com.blooddonor.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles all pages and actions for a logged-in Donor under "/donor".
 */
@Controller
@RequestMapping("/donor")
public class DonorController {

    private final CurrentUserService currentUser;
    private final RequestService requestService;
    private final DonorRepository donors;
    private final DonationRepository donations;

    public DonorController(CurrentUserService currentUser, RequestService requestService,
                           DonorRepository donors, DonationRepository donations) {
        this.currentUser = currentUser; this.requestService = requestService;
        this.donors = donors; this.donations = donations;
    }

    // Shows the donor dashboard: eligibility status, donation summary, and matching open requests
    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "false") boolean showIncompatible,
                            @RequestParam(defaultValue = "false") boolean showOtherDistricts,
                            Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        var donationList = donations.findByDonorOrderByDonationDateDesc(donor);
        var openRequests = requestService.openRequestsFor(donor, showIncompatible, showOtherDistricts);
        var compatibleIds = openRequests.stream()
                .filter(r -> com.blooddonor.util.BloodCompatibility.canDonate(donor.getBloodGroup(), r.getBloodGroup()))
                .map(BloodRequest::getId)
                .collect(java.util.stream.Collectors.toSet());
        model.addAttribute("donor", donor);
        model.addAttribute("showIncompatible", showIncompatible);
        model.addAttribute("showOtherDistricts", showOtherDistricts);
        model.addAttribute("openRequests", openRequests);
        model.addAttribute("compatibleIds", compatibleIds);
        model.addAttribute("respondedIds", requestService.respondedRequestIds(donor));
        model.addAttribute("totalDonations", donationList.size());
        return "donor/dashboard";
    }

    // Shows all open blood requests (optionally including incompatible groups and other districts)
    @GetMapping("/requests")
    public String requests(@RequestParam(defaultValue = "false") boolean showIncompatible,
                           @RequestParam(defaultValue = "false") boolean showOtherDistricts,
                           Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        var openRequests = requestService.openRequestsFor(donor, showIncompatible, showOtherDistricts);
        var compatibleIds = openRequests.stream()
                .filter(r -> com.blooddonor.util.BloodCompatibility.canDonate(donor.getBloodGroup(), r.getBloodGroup()))
                .map(BloodRequest::getId)
                .collect(java.util.stream.Collectors.toSet());
        model.addAttribute("donor", donor);
        model.addAttribute("showIncompatible", showIncompatible);
        model.addAttribute("showOtherDistricts", showOtherDistricts);
        model.addAttribute("openRequests", openRequests);
        model.addAttribute("compatibleIds", compatibleIds);
        model.addAttribute("respondedIds", requestService.respondedRequestIds(donor));
        return "donor/requests";
    }

    // Toggles the donor's "I can donate" / "Marked for donation" response for a request
    @PostMapping("/requests/{id}/respond")
    public String respond(@PathVariable Long id,
                          @RequestParam(defaultValue = "false") boolean showIncompatible,
                          @RequestParam(defaultValue = "false") boolean showOtherDistricts,
                          @RequestHeader(value = "Referer", required = false) String referer,
                          Authentication auth, RedirectAttributes flash) {
        Donor donor = currentUser.currentDonor(auth);
        boolean marked = requestService.respond(donor, id);
        flash.addFlashAttribute("success", marked
                ? "Marked for donation. The hospital can now see your response and phone number."
                : "Removed your donation mark for this request.");
        String target = (referer != null && referer.contains("/donor/dashboard"))
                ? "/donor/dashboard" : "/donor/requests";
        return "redirect:" + target
                + "?showIncompatible=" + showIncompatible
                + "&showOtherDistricts=" + showOtherDistricts;
    }

    // Opens the edit-profile form pre-filled with the donor's current information
    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        DonorProfileForm form = new DonorProfileForm();
        form.setName(donor.getName()); form.setPhone(donor.getPhone());
        form.setBloodGroup(donor.getBloodGroup()); form.setDistrict(donor.getDistrict());
        form.setArea(donor.getArea()); form.setGender(donor.getGender());
        form.setLastDonationDate(donor.getLastDonationDate());
        form.setAvailable(donor.isAvailable());
        model.addAttribute("form", form);
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("districts", District.values());
        return "donor/profile";
    }

    // Validates and saves updated donor profile details (name, phone, blood group, district, etc.)
    @PostMapping("/profile")
    @Transactional
    public String updateProfile(@Valid @ModelAttribute("form") DonorProfileForm form,
                                BindingResult result, Authentication auth,
                                Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("bloodGroups", BloodGroup.values());
            model.addAttribute("districts", District.values());
            return "donor/profile";
        }
        Donor donor = currentUser.currentDonor(auth);
        donor.setName(form.getName()); donor.setPhone(form.getPhone());
        donor.setBloodGroup(form.getBloodGroup()); donor.setDistrict(form.getDistrict());
        donor.setArea(form.getArea()); donor.setGender(form.getGender());
        donor.setLastDonationDate(form.getLastDonationDate());
        donor.setAvailable(form.isAvailable());
        donors.save(donor);
        flash.addFlashAttribute("success", "Profile updated.");
        return "redirect:/donor/dashboard";
    }

    // Toggles whether the donor is currently available to donate
    @PostMapping("/availability")
    @Transactional
    public String toggleAvailability(Authentication auth, RedirectAttributes flash) {
        Donor donor = currentUser.currentDonor(auth);
        donor.setAvailable(!donor.isAvailable());
        donors.save(donor);
        flash.addFlashAttribute("success",
                donor.isAvailable() ? "You are now marked available." : "You are now marked unavailable.");
        return "redirect:/donor/dashboard";
    }

    // Shows the donor's past completed donations
    @GetMapping("/history")
    public String history(Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        model.addAttribute("donor", donor);
        model.addAttribute("donations", donations.findByDonorOrderByDonationDateDesc(donor));
        return "donor/history";
    }
}
