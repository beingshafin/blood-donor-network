package com.blooddonor.dto;

import com.blooddonor.entity.BloodGroup;
import com.blooddonor.entity.District;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public class DonorProfileForm {
    @NotBlank @Size(max = 100)
    private String name;
    @NotBlank @Pattern(regexp = "01[3-9]\\d{8}", message = "Phone must be a Bangladeshi number like 01XXXXXXXXX")
    private String phone;
    @NotNull private BloodGroup bloodGroup;
    @NotNull private District district;
    @Size(max = 100) private String area;
    @Size(max = 10) private String gender;
    @PastOrPresent(message = "Last donation date cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate lastDonationDate;
    private boolean available;

    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone = v; }
    public BloodGroup getBloodGroup() { return bloodGroup; } public void setBloodGroup(BloodGroup v) { bloodGroup = v; }
    public District getDistrict() { return district; } public void setDistrict(District v) { district = v; }
    public String getArea() { return area; } public void setArea(String v) { area = v; }
    public String getGender() { return gender; } public void setGender(String v) { gender = v; }
    public LocalDate getLastDonationDate() { return lastDonationDate; } public void setLastDonationDate(LocalDate v) { lastDonationDate = v; }
    public boolean isAvailable() { return available; } public void setAvailable(boolean v) { available = v; }
}
