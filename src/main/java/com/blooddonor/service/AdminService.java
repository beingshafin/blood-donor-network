package com.blooddonor.service;

import com.blooddonor.entity.*;
import com.blooddonor.exception.ResourceNotFoundException;
import com.blooddonor.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Admin operations: verify hospitals and simple statistics. */
@Service
public class AdminService {

    private final HospitalRepository hospitals;
    private final UserRepository users;
    private final DonorRepository donors;
    private final BloodRequestRepository requests;

    public AdminService(HospitalRepository hospitals, UserRepository users,
                        DonorRepository donors, BloodRequestRepository requests) {
        this.hospitals = hospitals; this.users = users;
        this.donors = donors; this.requests = requests;
    }

    @Transactional(readOnly = true)
    public List<Hospital> allHospitals() { return hospitals.findAllByOrderByHospitalNameAsc(); }

    @Transactional
    public Hospital toggleVerified(Long hospitalId) {
        Hospital hospital = hospitals.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found."));
        hospital.setVerified(!hospital.isVerified());
        return hospitals.save(hospital);
    }

    @Transactional(readOnly = true)
    public List<User> allUsers() { return users.findAll(); }

    @Transactional(readOnly = true)
    public List<BloodRequest> allRequests() { return requests.findAllByOrderByCreatedAtDesc(); }

    /** Donor count for every blood group (including groups with zero donors). */
    @Transactional(readOnly = true)
    public Map<String, Long> donorCountPerBloodGroup() {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (BloodGroup group : BloodGroup.values()) {
            stats.put(group.getLabel(), donors.countByBloodGroup(group));
        }
        return stats;
    }

    @Transactional(readOnly = true)
    public long openRequests() { return requests.countByStatus(RequestStatus.OPEN); }

    @Transactional(readOnly = true)
    public long fulfilledRequests() { return requests.countByStatus(RequestStatus.FULFILLED); }
}
