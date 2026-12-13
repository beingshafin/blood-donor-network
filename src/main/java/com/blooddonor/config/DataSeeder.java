package com.blooddonor.config;

import com.blooddonor.entity.*;
import com.blooddonor.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

/**
 * Demo data, inserted only when the users table is empty.
 * Demo logins (see README): admin@blooddonor.local / admin123,
 * hospital1@blooddonor.local / hospital123, donor1@blooddonor.local / donor123
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final DonorRepository donors;
    private final HospitalRepository hospitals;
    private final BloodRequestRepository requests;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, DonorRepository donors, HospitalRepository hospitals,
                      BloodRequestRepository requests, PasswordEncoder encoder) {
        this.users = users; this.donors = donors; this.hospitals = hospitals;
        this.requests = requests; this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) return; // already seeded - do nothing

        users.save(new Admin("Site Admin", "admin@blooddonor.local",
                encoder.encode("admin123"), "01700000000"));

        String hospitalHash = encoder.encode("hospital123");
        Hospital dhaka = saveHospital("Dr. Rahman", "hospital1@blooddonor.local", hospitalHash,
                "01710000001", "Dhaka Medical College Hospital", District.DHAKA, "Secretariat Road, Dhaka");
        Hospital chattogram = saveHospital("Dr. Chowdhury", "hospital2@blooddonor.local", hospitalHash,
                "01710000002", "Chattogram Medical College Hospital", District.CHATTOGRAM, "K.B. Fazlul Kader Road");
        Hospital sylhet = saveHospital("Dr. Ahmed", "hospital3@blooddonor.local", hospitalHash,
                "01710000003", "Sylhet MAG Osmani Medical College Hospital", District.SYLHET, "Medical College Road");

        // ~40 donors: 8 per district across 5 districts, varied groups and dates.
        String donorHash = encoder.encode("donor123");
        District[] districts = {District.DHAKA, District.CHATTOGRAM, District.RAJSHAHI,
                                District.KHULNA, District.SYLHET};
        String[] areas = {"Mirpur", "Dhanmondi", "Uttara", "Motijheel",
                          "Agrabad", "Halishahar", "Sonadanga", "Zindabazar"};
        String[] names = {"Arif Hossain", "Fatema Begum", "Tanvir Islam", "Nusrat Jahan",
                          "Rakibul Hasan", "Sharmin Akter", "Mahmudul Karim", "Priya Das",
                          "Hasan Mahmud", "Ayesha Siddiqua", "Imran Khan", "Sabrina Rahman",
                          "Kamal Uddin", "Rina Parvin", "Shakib Ahmed", "Mitu Rani",
                          "Farhan Chowdhury", "Laila Noor", "Rashed Khan", "Tania Sultana"};
        BloodGroup[] groups = BloodGroup.values();

        int n = 0;
        for (District district : districts) {
            for (int i = 0; i < 8; i++) {
                n++;
                Donor donor = new Donor(names[(n - 1) % names.length] + (n > names.length ? " " + n : ""),
                        "donor" + n + "@blooddonor.local", donorHash,
                        String.format("017%08d", n),
                        groups[(n - 1) % groups.length], district, areas[(n - 1) % areas.length]);
                // Varied last-donation dates: never / long ago (eligible) / recent (not yet)
                switch (n % 4) {
                    case 0 -> donor.setLastDonationDate(null);                       // never donated
                    case 1 -> donor.setLastDonationDate(LocalDate.now().minusDays(120L + n)); // eligible
                    case 2 -> donor.setLastDonationDate(LocalDate.now().minusDays(30));       // too recent
                    default -> donor.setLastDonationDate(LocalDate.now().minusDays(95));      // just eligible
                }
                donor.setAvailable(n % 9 != 0); // a few donors unavailable
                donors.save(donor);
            }
        }

        // A few sample open requests so the demo has something to show immediately.
        requests.saveAll(List.of(
            new BloodRequest(dhaka, BloodGroup.A_POSITIVE, 2, Urgency.CRITICAL,
                    District.DHAKA, LocalDate.now().plusDays(1), "Emergency surgery patient"),
            new BloodRequest(dhaka, BloodGroup.O_NEGATIVE, 1, Urgency.MEDIUM,
                    District.DHAKA, LocalDate.now().plusDays(3), "Thalassemia patient, regular transfusion"),
            new BloodRequest(chattogram, BloodGroup.B_POSITIVE, 3, Urgency.MEDIUM,
                    District.CHATTOGRAM, LocalDate.now().plusDays(2), "Accident victim"),
            new BloodRequest(sylhet, BloodGroup.AB_POSITIVE, 1, Urgency.LOW,
                    District.SYLHET, LocalDate.now().plusDays(5), "Planned operation next week")
        ));
    }

    private Hospital saveHospital(String contact, String email, String hash, String phone,
                                  String hospitalName, District district, String address) {
        Hospital hospital = new Hospital(contact, email, hash, phone, hospitalName, district, address);
        hospital.setVerified(true); // seeded hospitals start verified
        return hospitals.save(hospital);
    }
}
