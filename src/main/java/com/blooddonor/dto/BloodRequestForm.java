package com.blooddonor.dto;

import com.blooddonor.entity.BloodGroup;
import com.blooddonor.entity.District;
import com.blooddonor.entity.Urgency;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public class BloodRequestForm {
    @NotNull(message = "Select a blood group") private BloodGroup bloodGroup;
    @Min(value = 1, message = "Units must be between 1 and 10")
    @Max(value = 10, message = "Units must be between 1 and 10")
    private int units = 1;
    @NotNull private Urgency urgency = Urgency.MEDIUM;
    @NotNull private District district;
    @NotNull @FutureOrPresent(message = "Needed-by date cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate neededBy;
    @Size(max = 300) private String note;

    public BloodGroup getBloodGroup() { return bloodGroup; } public void setBloodGroup(BloodGroup v) { bloodGroup = v; }
    public int getUnits() { return units; } public void setUnits(int v) { units = v; }
    public Urgency getUrgency() { return urgency; } public void setUrgency(Urgency v) { urgency = v; }
    public District getDistrict() { return district; } public void setDistrict(District v) { district = v; }
    public LocalDate getNeededBy() { return neededBy; } public void setNeededBy(LocalDate v) { neededBy = v; }
    public String getNote() { return note; } public void setNote(String v) { note = v; }
}
