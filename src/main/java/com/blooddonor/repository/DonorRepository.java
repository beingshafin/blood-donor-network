package com.blooddonor.repository;

import com.blooddonor.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {
    Optional<Donor> findByEmail(String email);
    long countByBloodGroup(BloodGroup bloodGroup);

    /**
     * Eligible donors for a request. The 90-day cutoff is computed in Java and
     * passed in, so the JPQL needs no database-specific date functions.
     */
    @Query("SELECT d FROM Donor d WHERE d.district = :district AND d.available = true " +
           "AND d.bloodGroup IN :groups " +
           "AND (d.lastDonationDate IS NULL OR d.lastDonationDate <= :cutoff)")
    List<Donor> findEligible(@Param("district") District district,
                             @Param("groups") Collection<BloodGroup> groups,
                             @Param("cutoff") LocalDate cutoff);

    @Query("SELECT d FROM Donor d WHERE d.available = true " +
           "AND d.bloodGroup IN :groups " +
           "AND (d.lastDonationDate IS NULL OR d.lastDonationDate <= :cutoff)")
    List<Donor> findEligibleAllDistricts(@Param("groups") Collection<BloodGroup> groups,
                                         @Param("cutoff") LocalDate cutoff);
}
