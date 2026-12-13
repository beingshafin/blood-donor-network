package com.blooddonor.dto;

import com.blooddonor.entity.BloodGroup;
import com.blooddonor.entity.District;
import jakarta.validation.constraints.*;

/** Form backing object for donor registration (keeps the entity clean). */
public class DonorRegistrationForm {
    @NotBlank(message = "Name is required") @Size(max = 100)
    private String name;
    @NotBlank @Email(message = "Enter a valid email") @Size(max = 150)
    private String email;
    @NotBlank @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    @NotBlank @Pattern(regexp = "01[3-9]\\d{8}", message = "Phone must be a Bangladeshi number like 01XXXXXXXXX")
    private String phone;
    @NotNull(message = "Select your blood group")
    private BloodGroup bloodGroup;
    @NotNull(message = "Select your district")
    private District district;
    @Size(max = 100)
    private String area;

    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getPassword() { return password; } public void setPassword(String v) { password = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone = v; }
    public BloodGroup getBloodGroup() { return bloodGroup; } public void setBloodGroup(BloodGroup v) { bloodGroup = v; }
    public District getDistrict() { return district; } public void setDistrict(District v) { district = v; }
    public String getArea() { return area; } public void setArea(String v) { area = v; }
}
