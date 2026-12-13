package com.blooddonor.service;

import com.blooddonor.entity.BloodRequest;
import com.blooddonor.entity.Donor;
import com.blooddonor.repository.DonorRepository;
import com.blooddonor.util.BloodCompatibility;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * The heart of the project: who can donate for a request?
 * Eligible = compatible blood group + same district + available
 *            + last donation null or at least 90 days ago.
 */
@Service
public class DonorMatchingService {

    private final DonorRepository donors;
    public DonorMatchingService(DonorRepository donors) { this.donors = donors; }

    /** Two lists so the UI can show exact matches first. */
    public record MatchResult(List<Donor> exactMatches, List<Donor> compatibleDonors) { }

    @Transactional(readOnly = true)
    public MatchResult findMatches(BloodRequest request) {
        return findMatches(request, false);
    }

    @Transactional(readOnly = true)
    public MatchResult findMatches(BloodRequest request, boolean includeOtherDistricts) {
        LocalDate cutoff = LocalDate.now().minusDays(Donor.MIN_DAYS_BETWEEN_DONATIONS);
        var groups = BloodCompatibility.donorGroupsFor(request.getBloodGroup());
        List<Donor> eligible = includeOtherDistricts
                ? donors.findEligibleAllDistricts(groups, cutoff)
                : donors.findEligible(request.getDistrict(), groups, cutoff);

        // Longest since last donation first; never-donated (null) comes first of all.
        Comparator<Donor> byWaitingLongest = Comparator.comparing(
                Donor::getLastDonationDate,
                Comparator.nullsFirst(Comparator.naturalOrder()));
        eligible.sort(byWaitingLongest);

        List<Donor> exact = eligible.stream()
                .filter(d -> d.getBloodGroup() == request.getBloodGroup()).toList();
        List<Donor> compatible = eligible.stream()
                .filter(d -> d.getBloodGroup() != request.getBloodGroup()).toList();
        return new MatchResult(exact, compatible);
    }
}
