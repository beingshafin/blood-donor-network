package com.blooddonor.repository;

import com.blooddonor.entity.Donation;
import com.blooddonor.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    // Fetch request + hospital for the history page (open-in-view is off).
    @Query("SELECT d FROM Donation d LEFT JOIN FETCH d.request r LEFT JOIN FETCH r.hospital " +
           "WHERE d.donor = :donor ORDER BY d.donationDate DESC")
    List<Donation> findByDonorOrderByDonationDateDesc(@Param("donor") Donor donor);
}
