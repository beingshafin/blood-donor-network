package com.blooddonor.service;

import com.blooddonor.entity.Donor;
import com.blooddonor.entity.Hospital;
import com.blooddonor.exception.ResourceNotFoundException;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.repository.HospitalRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/** Small helper: turn the logged-in email into the Donor/Hospital entity. */
@Service
public class CurrentUserService {
    private final DonorRepository donors;
    private final HospitalRepository hospitals;

    public CurrentUserService(DonorRepository donors, HospitalRepository hospitals) {
        this.donors = donors; this.hospitals = hospitals;
    }

    public Donor currentDonor(Authentication auth) {
        return donors.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Donor account not found."));
    }

    public Hospital currentHospital(Authentication auth) {
        return hospitals.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Hospital account not found."));
    }
}
