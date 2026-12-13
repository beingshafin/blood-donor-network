package com.blooddonor.repository;

import com.blooddonor.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    List<BloodRequest> findByHospitalOrderByCreatedAtDesc(Hospital hospital);

    // JOIN FETCH loads the hospital too, because templates display its name
    // and open-in-view is off (no lazy loading while rendering).
    @Query("SELECT r FROM BloodRequest r JOIN FETCH r.hospital " +
           "WHERE r.district = :district AND r.status = :status ORDER BY r.neededBy ASC")
    List<BloodRequest> findByDistrictAndStatusOrderByNeededByAsc(
            @Param("district") District district, @Param("status") RequestStatus status);

    @Query("SELECT r FROM BloodRequest r JOIN FETCH r.hospital " +
           "WHERE r.status = :status ORDER BY r.neededBy ASC")
    List<BloodRequest> findByStatusOrderByNeededByAsc(@Param("status") RequestStatus status);

    @Query("SELECT r FROM BloodRequest r JOIN FETCH r.hospital ORDER BY r.createdAt DESC")
    List<BloodRequest> findAllByOrderByCreatedAtDesc();

    long countByStatus(RequestStatus status);
}
