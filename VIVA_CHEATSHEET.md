# Blood Donor Network — Viva Cheat Sheet (Max 5 Pages)

> **প্রজেক্টের মূল কথা (১ লাইনে):** এটি একটি **Java Spring Boot + MySQL + Thymeleaf** ওয়েব অ্যাপ্লিকেশন, যা একই জেলার (District) রক্তের জরুরি প্রয়োজনে থাকা Hospital-গুলোর সাথে যোগ্য (Eligible) Donor-দের সংযোগ ঘটায়।

---

## Page 1: টেকনোলজি স্ট্যাক (কোনটার কাজ কী — একদম সহজ ভাষায়)

1. **Java 17 (Programming Language):** পুরো প্রজেক্টের মূল ভাষা। সব লজিক, ক্যালকুলেশন, এবং ডাটা মডেল Java ক্লাস দিয়ে লেখা।
2. **Spring Boot 3.4 (Backend Framework):** Java-তে দ্রুত ওয়েব অ্যাপ বানানোর ফ্রেমওয়ার্ক। এটি অটোমেটিক সার্ভার (Embedded Tomcat on port `8080`), রাউটিং, সিকিউরিটি ও ডাটাবেজ কানেকশন ম্যানেজ করে।
3. **Spring Data JPA / Hibernate (ORM):** Java ক্লাস (`Entity`) থেকে অটোমেটিক MySQL টেবিল তৈরি করে এবং SQL না লিখেই ডাটা সেভ/খুঁজে বের করে (`Repository`)।
4. **MySQL (Database on filess.io):** সব ইউজার, রক্তের রিকোয়েস্ট ও ডোনেশন হিস্ট্রি স্থায়ীভাবে সেভ থাকে।
5. **Spring Security (Security):** লগইন, লগআউট, **BCrypt** দিয়ে পাসওয়ার্ড এনক্রিপ্ট করা, এবং রোল-বেসড অ্যাক্সেস (`/donor/**`, `/hospital/**`, `/admin/**`) নিয়ন্ত্রণ করে।
6. **Thymeleaf + Custom CSS (Frontend):** সার্ভার থেকে পাঠানো ডাটা HTML পেজে দেখায় এবং লাইট/ডার্ক মোড ও রেসপন্সিভ ডিজাইন দেয়।
7. **Docker + Render (Hosting):** পুরো অ্যাপকে একটি কনটেইনারে (`Dockerfile`) প্যাকেজ করে ক্লাউডে লাইভ হোস্ট করে।

---

## Page 2: প্রজেক্টের আর্কিটেকচার (MVC Pattern কীভাবে কাজ করে?)

একজন ইউজার যখন ব্রাউজারে কোনো বাটনে ক্লিক করে, তখন রিকোয়েস্টটি ৪টি ধাপে কাজ করে:

```text
Browser (Thymeleaf HTML)
   ↓  (HTTP GET / POST)
Controller (যেমন: DonorController, HospitalController)
   ↓  (ব্যবসায়িক নিয়ম চেক করে)
Service (যেমন: RequestService, DonorMatchingService)
   ↓  (ডাটাবেজ থেকে ডাটা আনে/রাখে)
Repository (যেমন: DonorRepository)  ──►  MySQL Database
```

### OOP (Object-Oriented Programming) কনসেপ্টগুলো কোথায় আছে?
- **Inheritance (উত্তরাধিকার):** `User` হলো একটি `abstract` বেস ক্লাস। `Donor`, `Hospital`, এবং `Admin` ক্লাসগুলো `User` থেকে `extends` করে (তাই সবারই `name`, `email`, `password`, `phone`, `role` আছে)।
- **Polymorphism (বহুরূপতা):** `User` ক্লাসে `getDashboardUrl()` মেথড আছে। `Donor` রিটার্ন করে `/donor/dashboard`, `Hospital` রিটার্ন করে `/hospital/dashboard`, `Admin` রিটার্ন করে `/admin/dashboard`। লগইনের পর `SecurityConfig` শুধু `user.getDashboardUrl()` কল করেই সঠিক ড্যাশবোর্ডে পাঠিয়ে দেয়!
- **Encapsulation:** সব Entity ও DTO ফিল্ড `private`, এবং Getter/Setter দিয়ে অ্যাক্সেস করা হয়।

---

## Page 3: ৫ জন মেম্বারের কাজের ভাগ (Viva Credit Division)

| মেম্বার | রোল (Role) | দায়িত্ব | মূল ফাইলসমূহ |
|---|---|---|---|
| **Member 1** | **Database & Domain Architect** | MySQL টেবিল ডিজাইন, Entity রিলেশনশিপ, Repository কুয়েরি | `entity/*`, `repository/*`, `application-mysql.properties` |
| **Member 2** | **Core Business Logic & Matching** | ৯০ দিনের ডোনেশন রুল, ABO/Rh ব্লাড ম্যাচিং, এরর হ্যান্ডলিং | `DonorMatchingService`, `RequestService`, `BloodCompatibility`, `exception/*` |
| **Member 3** | **Security & Data Seeding** | লগইন, BCrypt পাসওয়ার্ড হ্যাশিং, রোল পারমিশন, ডেমো ডাটা | `SecurityConfig`, `DataSeeder`, `CustomUserDetailsService`, `GlobalModelAdvice` |
| **Member 4** | **Web Controllers & Validation** | URL রাউটিং, ফর্ম ভ্যালিডেশন (DTO), পেজ রিডাইরেক্ট | `HomeController`, `AuthController`, `DonorController`, `HospitalController`, `AdminController`, `dto/*` |
| **Member 5** | **Frontend UI/UX & DevOps** | সব HTML পেজ, ডার্ক মোড, রেসপন্সিভ CSS, Docker ও Render হোস্টিং | `templates/**`, `static/css/style.css`, `Dockerfile`, `pom.xml` |

---

## Page 4: প্রজেক্টের মূল বিজনেস লজিক (স্যার সবচেয়ে বেশি যেগুলো জিজ্ঞাসা করবেন)

1. **৯০ দিনের ডোনেশন রুল (90-Day Rule):**
   - `Donor.java`-তে `MIN_DAYS_BETWEEN_DONATIONS = 90` সেট করা আছে।
   - একজন Donor রক্ত দিলে তার `lastDonationDate` আপডেট হয়। এরপর ৯০ দিন পূর্ণ না হওয়া পর্যন্ত `isEligibleNow()` `false` রিটার্ন করে এবং তাকে আর কোনো ম্যাচিং লিস্টে দেখানো হয় না।
2. **ব্লাড গ্রুপ কম্প্যাটিবিলিটি (`BloodCompatibility.java`):**
   - `O-` হলো Universal Donor (সবাইকে দিতে পারে)।
   - `AB+` হলো Universal Recipient (সবার থেকে নিতে পারে)।
   - `DonorMatchingService` প্রথমে `exactMatches` (একই ব্লাড গ্রুপ) এবং পরে `compatibleDonors` (ভিন্ন কিন্তু ম্যাচিং গ্রুপ) আলাদা করে দেখায়, যাতে `lastDonationDate` সবচেয়ে পুরোনো বা কখনো দেয়নি এমন Donor আগে থাকে।
3. **Hospital Verification:**
   - নতুন Hospital রেজিস্টার করলে `verified = false` থাকে। **Admin** `/admin/dashboard` থেকে **Verify** না করা পর্যন্ত Hospital কোনো Blood Request পোস্ট করতে পারে না।
4. **Donor Response & Fulfilment:**
   - Donor **I can donate** ক্লিক করলে `RequestResponse` সেভ হয় এবং বাটন সবুজ (`✓ Marked for donation`) হয়; আবার ক্লিক করলে রিমুভ হয়।
   - Hospital ডোনার সিলেক্ট করে **Mark as fulfilled** করলে `Donation` রেকর্ড তৈরি হয়, Donor-এর `lastDonationDate` আজকের তারিখ হয়, এবং রিকোয়েস্টটি `FULFILLED` হয়ে যায়।

---

## Page 5: সম্ভাব্য ভাইভা প্রশ্ন ও সহজ উত্তর (Quick Q&A)

- **Q1: পাসওয়ার্ড কি ডাটাবেজে প্লেন টেক্সটে সেভ হয়?**
  - **উত্তর:** না। `SecurityConfig`-এ `BCryptPasswordEncoder` ব্যবহার করা হয়েছে, তাই পাসওয়ার্ড হ্যাশ (encrypt) হয়ে সেভ হয়।
- **Q2: `application.properties`-এ `open-in-view=false` কেন দেওয়া হয়েছে?**
  - **উত্তর:** filess.io ফ্রি MySQL প্ল্যানে সর্বোচ্চ ৫টি কানেকশন পাওয়া যায়। `open-in-view=false` দিলে ডাটাবেজ কানেকশন দ্রুত রিলিজ হয়।
- **Q3: `Donor`, `Hospital`, `Admin` কি আলাদা টেবিলে থাকে?**
  - **উত্তর:** হ্যাঁ, `User` ক্লাসে `@Inheritance(strategy = InheritanceType.JOINED)` ব্যবহার করা হয়েছে। তাই কমন তথ্য `users` টেবিলে আর আলাদা তথ্য `donors`, `hospitals`, `admins` টেবিলে থাকে।
- **Q4: যদি কোনো ইউজার ভুল URL বা অযোগ্য রিকোয়েস্টে যায়, তখন কী হয়?**
  - **উত্তর:** `GlobalExceptionHandler` (`@ControllerAdvice`) এররটি ধরে সুন্দরভাবে `error.html` পেজ দেখায়।
- **Q5: প্রজেক্টটি কোথায় এবং কীভাবে হোস্ট করা হয়েছে?**
  - **উত্তর:** কোডটি `Dockerfile` দিয়ে প্যাকেজ করে **Render**-এ হোস্ট করা হয়েছে এবং MySQL ডাটাবেজ **filess.io**-তে রাখা হয়েছে।
