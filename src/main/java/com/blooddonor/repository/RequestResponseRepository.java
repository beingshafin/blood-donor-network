package com.blooddonor.repository;

import com.blooddonor.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RequestResponseRepository extends JpaRepository<RequestResponse, Long> {
    // Fetch the donor too: the hospital page shows donor name/phone (open-in-view is off).
    @Query("SELECT resp FROM RequestResponse resp JOIN FETCH resp.donor " +
           "WHERE resp.request = :request ORDER BY resp.respondedAt ASC")
    List<RequestResponse> findByRequestOrderByRespondedAtAsc(@Param("request") BloodRequest request);

    boolean existsByRequestAndDonor(BloodRequest request, Donor donor);

    void deleteByRequestAndDonor(BloodRequest request, Donor donor);

    @Query("SELECT resp.request.id FROM RequestResponse resp WHERE resp.donor = :donor")
    List<Long> findRequestIdsByDonor(@Param("donor") Donor donor);
}
