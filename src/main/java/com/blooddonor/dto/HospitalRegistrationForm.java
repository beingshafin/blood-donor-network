package com.blooddonor.dto;

import com.blooddonor.entity.District;
import jakarta.validation.constraints.*;

public class HospitalRegistrationForm {
    @NotBlank(message = "Contact person name is required") @Size(max = 100)
    private String name;
    @NotBlank @Email(message = "Enter a valid email") @Size(max = 150)
    private String email;
    @NotBlank @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    @NotBlank @Pattern(regexp = "01[3-9]\\d{8}", message = "Phone must be a Bangladeshi number like 01XXXXXXXXX")
    private String phone;
    @NotBlank(message = "Hospital name is required") @Size(max = 150)
    private String hospitalName;
    @NotNull(message = "Select your district")
    private District district;
    @Size(max = 250)
    private String address;

    public String getName() { return name; } public void setName(String v) { name = v; }
    public String getEmail() { return email; } public void setEmail(String v) { email = v; }
    public String getPassword() { return password; } public void setPassword(String v) { password = v; }
    public String getPhone() { return phone; } public void setPhone(String v) { phone = v; }
    public String getHospitalName() { return hospitalName; } public void setHospitalName(String v) { hospitalName = v; }
    public District getDistrict() { return district; } public void setDistrict(District v) { district = v; }
    public String getAddress() { return address; } public void setAddress(String v) { address = v; }
}
