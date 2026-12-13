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

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "false") boolean showIncompatible,
                            Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        var donationList = donations.findByDonorOrderByDonationDateDesc(donor);
        var openRequests = requestService.openRequestsFor(donor, showIncompatible);
        var compatibleIds = openRequests.stream()
                .filter(r -> com.blooddonor.service.BloodCompatibility.canDonate(donor.getBloodGroup(), r.getBloodGroup()))
                .map(BloodRequest::getId)
                .collect(java.util.stream.Collectors.toSet());
        model.addAttribute("donor", donor);
        model.addAttribute("showIncompatible", showIncompatible);
        model.addAttribute("openRequests", openRequests);
        model.addAttribute("compatibleIds", compatibleIds);
        model.addAttribute("respondedIds", requestService.respondedRequestIds(donor));
        model.addAttribute("totalDonations", donationList.size());
        return "donor/dashboard";
    }

    @GetMapping("/requests")
    public String requests(@RequestParam(defaultValue = "false") boolean showIncompatible,
                           Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        var openRequests = requestService.openRequestsFor(donor, showIncompatible);
        var compatibleIds = openRequests.stream()
                .filter(r -> com.blooddonor.service.BloodCompatibility.canDonate(donor.getBloodGroup(), r.getBloodGroup()))
                .map(BloodRequest::getId)
                .collect(java.util.stream.Collectors.toSet());
        model.addAttribute("donor", donor);
        model.addAttribute("showIncompatible", showIncompatible);
        model.addAttribute("openRequests", openRequests);
        model.addAttribute("compatibleIds", compatibleIds);
        model.addAttribute("respondedIds", requestService.respondedRequestIds(donor));
        return "donor/requests";
    }

    @PostMapping("/requests/{id}/respond")
    public String respond(@PathVariable Long id,
                          @RequestParam(defaultValue = "false") boolean showIncompatible,
                          @RequestHeader(value = "Referer", required = false) String referer,
                          Authentication auth, RedirectAttributes flash) {
        Donor donor = currentUser.currentDonor(auth);
        boolean marked = requestService.respond(donor, id);
        flash.addFlashAttribute("success", marked
                ? "Marked for donation. The hospital can now see your response and phone number."
                : "Removed your donation mark for this request.");
        String target = (referer != null && referer.contains("/donor/dashboard"))
                ? "/donor/dashboard" : "/donor/requests";
        return "redirect:" + target + (showIncompatible ? "?showIncompatible=true" : "");
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        DonorProfileForm form = new DonorProfileForm();
        form.setName(donor.getName()); form.setPhone(donor.getPhone());
        form.setBloodGroup(donor.getBloodGroup()); form.setDistrict(donor.getDistrict());
        form.setArea(donor.getArea()); form.setLastDonationDate(donor.getLastDonationDate());
        form.setAvailable(donor.isAvailable());
        model.addAttribute("form", form);
        model.addAttribute("bloodGroups", BloodGroup.values());
        model.addAttribute("districts", District.values());
        return "donor/profile";
    }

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
        donor.setArea(form.getArea()); donor.setLastDonationDate(form.getLastDonationDate());
        donor.setAvailable(form.isAvailable());
        donors.save(donor);
        flash.addFlashAttribute("success", "Profile updated.");
        return "redirect:/donor/dashboard";
    }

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

    @GetMapping("/history")
    public String history(Authentication auth, Model model) {
        Donor donor = currentUser.currentDonor(auth);
        model.addAttribute("donor", donor);
        model.addAttribute("donations", donations.findByDonorOrderByDonationDateDesc(donor));
        return "donor/history";
    }
}
