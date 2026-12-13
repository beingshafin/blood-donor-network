package com.blooddonor.service;

import com.blooddonor.dto.DonorRegistrationForm;
import com.blooddonor.dto.HospitalRegistrationForm;
import com.blooddonor.entity.Donor;
import com.blooddonor.entity.Hospital;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.repository.HospitalRepository;
import com.blooddonor.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates accounts. Passwords are BCrypt-hashed here, never stored in plain text. */
@Service
public class RegistrationService {

    private final UserRepository users;
    private final DonorRepository donors;
    private final HospitalRepository hospitals;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository users, DonorRepository donors,
                               HospitalRepository hospitals, PasswordEncoder passwordEncoder) {
        this.users = users; this.donors = donors;
        this.hospitals = hospitals; this.passwordEncoder = passwordEncoder;
    }

    public boolean emailTaken(String email) {
        return email != null && users.existsByEmail(email.trim().toLowerCase());
    }

    @Transactional
    public Donor registerDonor(DonorRegistrationForm f) {
        Donor donor = new Donor(f.getName().trim(), f.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(f.getPassword()), f.getPhone().trim(),
                f.getBloodGroup(), f.getDistrict(), f.getArea());
        return donors.save(donor);
    }

    @Transactional
    public Hospital registerHospital(HospitalRegistrationForm f) {
        Hospital hospital = new Hospital(f.getName().trim(), f.getEmail().trim().toLowerCase(),
                passwordEncoder.encode(f.getPassword()), f.getPhone().trim(),
                f.getHospitalName().trim(), f.getDistrict(), f.getAddress());
        return hospitals.save(hospital); // verified = false until an admin approves
    }
}
