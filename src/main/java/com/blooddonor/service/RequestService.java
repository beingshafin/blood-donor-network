package com.blooddonor.service;

import com.blooddonor.dto.BloodRequestForm;
import com.blooddonor.entity.*;
import com.blooddonor.exception.NotEligibleException;
import com.blooddonor.exception.ResourceNotFoundException;
import com.blooddonor.repository.*;
import com.blooddonor.util.BloodCompatibility;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

/** All blood-request business rules. Controllers only call these methods. */
@Service
public class RequestService {

    private final BloodRequestRepository requests;
    private final RequestResponseRepository responses;
    private final DonationRepository donations;
    private final DonorRepository donors;

    public RequestService(BloodRequestRepository requests, RequestResponseRepository responses,
                          DonationRepository donations, DonorRepository donors) {
        this.requests = requests; this.responses = responses;
        this.donations = donations; this.donors = donors;
    }

    @Transactional
    public BloodRequest createRequest(Hospital hospital, BloodRequestForm f) {
        if (!hospital.isVerified()) {
            throw new NotEligibleException("Your hospital is not verified yet, so you cannot post requests.");
        }
        return requests.save(new BloodRequest(hospital, f.getBloodGroup(), f.getUnits(),
                f.getUrgency(), f.getDistrict(), f.getNeededBy(), f.getNote()));
    }

    @Transactional(readOnly = true)
    public List<BloodRequest> requestsOf(Hospital hospital) {
        return requests.findByHospitalOrderByCreatedAtDesc(hospital);
    }

    /** Load a request and make sure it belongs to this hospital. */
    @Transactional(readOnly = true)
    public BloodRequest ownRequest(Hospital hospital, Long id) {
        BloodRequest request = requests.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found."));
        if (!request.getHospital().getId().equals(hospital.getId())) {
            throw new ResourceNotFoundException("Request not found.");
        }
        return request;
    }

    /** Open requests for the donor, optionally including incompatible groups and other districts. */
    @Transactional(readOnly = true)
    public List<BloodRequest> openRequestsFor(Donor donor, boolean includeIncompatible, boolean includeOtherDistricts) {
        List<BloodRequest> list = includeOtherDistricts
                ? requests.findByStatusOrderByNeededByAsc(RequestStatus.OPEN)
                : requests.findByDistrictAndStatusOrderByNeededByAsc(donor.getDistrict(), RequestStatus.OPEN);
        if (includeIncompatible) {
            return list;
        }
        return list.stream()
                .filter(r -> BloodCompatibility.canDonate(donor.getBloodGroup(), r.getBloodGroup()))
                .toList();
    }

    /** IDs of requests this donor has already marked for donation. */
    @Transactional(readOnly = true)
    public java.util.Set<Long> respondedRequestIds(Donor donor) {
        return new java.util.HashSet<>(responses.findRequestIdsByDonor(donor));
    }

    /** Donor clicks "I can donate". Returns false if they had already responded. */
    @Transactional
    public boolean respond(Donor donor, Long requestId) {
        BloodRequest request = requests.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found."));
        if (request.getStatus() != RequestStatus.OPEN) {
            throw new NotEligibleException("This request is no longer open.");
        }
        if (!BloodCompatibility.canDonate(donor.getBloodGroup(), request.getBloodGroup())) {
            throw new NotEligibleException("Your blood group is not compatible with this request.");
        }
        if (donor.getDistrict() != request.getDistrict()) {
            throw new NotEligibleException("This request is in a different district.");
        }
        if (!donor.isEligibleNow()) {
            throw new NotEligibleException(donor.isAvailable()
                    ? "You must wait " + donor.daysUntilEligible() + " more day(s) before donating again."
                    : "You are marked as unavailable. Turn availability on first.");
        }
        if (responses.existsByRequestAndDonor(request, donor)) {
            responses.deleteByRequestAndDonor(request, donor);
            return false;
        }
        responses.save(new RequestResponse(request, donor));
        return true;
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> responsesOf(BloodRequest request) {
        return responses.findByRequestOrderByRespondedAtAsc(request);
    }

    /**
     * Hospital marks a request fulfilled and picks who actually donated.
     * Creates a Donation per donor and resets their 90-day clock to today.
     */
    @Transactional
    public void fulfil(Hospital hospital, Long requestId, List<Long> donorIds) {
        BloodRequest request = ownRequest(hospital, requestId);
        if (request.getStatus() != RequestStatus.OPEN) {
            throw new NotEligibleException("Only an open request can be marked as fulfilled.");
        }
        if (donorIds != null) {
            for (Long donorId : new java.util.LinkedHashSet<>(donorIds)) { // de-duplicated
                Donor donor = donors.findById(donorId)
                        .orElseThrow(() -> new ResourceNotFoundException("Donor not found."));
                donations.save(new Donation(donor, request, LocalDate.now()));
                donor.setLastDonationDate(LocalDate.now());
                donors.save(donor);
            }
        }
        request.setStatus(RequestStatus.FULFILLED);
        requests.save(request);
    }

    @Transactional
    public void cancel(Hospital hospital, Long requestId) {
        BloodRequest request = ownRequest(hospital, requestId);
        if (request.getStatus() == RequestStatus.OPEN) {
            request.setStatus(RequestStatus.CANCELLED);
            requests.save(request);
        }
    }
}
