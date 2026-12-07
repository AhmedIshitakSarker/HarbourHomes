# ICT372 Mobile Computing – Assessment 2: Real Estate Agency App

| | |
|---|---|
| **Student name** | Ahmed Ishtiak Sarker |
| **Student ID** | 20036243 |
| **Subject** | ICT372 Mobile Computing (T326) |
| **Tutor** | _tutor name_ |
| **Weighting / Due** | 25% / Week 6 |
| **Language / Tools** | Java, XML, Android Studio |

---

## 1. Overview

A multi-page Android listings app for a fictitious real estate agency
(**Harbour Homes**). Customers move through several screens, choose
Buy / Sell / Rent, set search criteria, and see matching property listings.

The app demonstrates:
- **Intents** for navigation and data passing (`putExtra()` / `getIntent().getExtras()`)
- **Privacy by design**, aligned with **GDPR** and the **Australian Privacy Principles (APPs)**
- Input validation with **Toast** and **Snackbar** feedback

---

## 2. Screens and Features

| # | Screen | Key features |
|---|---|---|
| 1 | Start | Logo, agency name, privacy statement, **compulsory checkbox**, Start button |
| 2 | Profile | Name, phone, address, email, licence number, state (Spinner) |
| 3 | Date of birth | Calendar picker, auto-calculated age, registration date = system date |
| 4 | Category | Buy / Sell / Rent, "vision for the future" image |
| 5 | Criteria | Property type, suburb, price range, bedrooms, year built, dimensions, notes |
| 6 | Listings | Properties filtered by category and criteria, with images and details |
| 7 | Summary | All collected data, **Edit** button per section, external links |

**On every page:** progress/status bar, Back and Next buttons, floating action button (FAB) that opens the email app.

**External links:** nsw.gov.au, austrac.gov.au, ses.nsw.gov.au (plus Service NSW and Fair Trading).

---

## 3. Project Structure

```
app/src/main/
├── java/.../
│   ├── StartActivity.java
│   ├── ProfileActivity.java
│   ├── BirthDateActivity.java
│   ├── CategoryActivity.java
│   ├── CriteriaActivity.java
│   ├── ListingsActivity.java
│   ├── SummaryActivity.java
│   ├── BaseActivity.java      (shared layout and explicit Intent navigation)
│   ├── CustomerData.java      (session fields and independent edit snapshots)
│   ├── SessionCipher.java     (AES-GCM encrypted Intent and rotation payloads)
│   ├── Validation.java        (profile, date and numeric range checks)
│   ├── PropertyRepository.java (24 fictional listings and filtering)
│   └── Property.java          (listing model)
└── res/
    ├── layout/                (one XML per activity)
    ├── drawable/              (logo, property images, icons)
    └── values/                (strings, colours, themes)
```

---

## 4. Data Flow

```
Start --(consent)--> Profile --(name, phone, address, email, licence, state, dob, age, regDate)-->
Category --(category)--> Criteria --(type, suburb, price, beds, year, size, notes)-->
Listings --(selected property)--> Summary --(Edit)--> back to the relevant page
```

Intent keys used: `au.edu.harbourhomes.SEALED_CUSTOMER` contains the encrypted customer bundle; `editing` identifies an edit flow; `original` contains the encrypted snapshot used by Cancel. `BaseActivity` sends these using `putExtra()` and reads them using `getIntent().getExtras()`.

The Date of Birth activity sits between Profile and Category. Age is calculated from the birth date rather than stored separately. Each screen finishes after opening the next screen, so Back explicitly opens the previous screen with current data.

---

## 5. Privacy and Compliance (GDPR + APPs)

- [ ] Compulsory consent checkbox on the Start page (Start disabled until ticked)
- [ ] Privacy statement explains **why** data is collected and shared (research, partners, government reporting, advertising)
- [ ] Data minimisation: only needed fields collected
- [ ] No personal data written to logs or stored in plain text
- [ ] Right to **access**: Summary page shows all data
- [ ] Right to **delete**: "Delete my data" button clears everything
- [ ] Privacy notices shown where data is entered

---

## 6. How to Run

1. Open the project in Android Studio.
2. Let Gradle sync finish.
3. Create or select an emulator (Device Manager).
4. Press **Run**.

Build requirements: Android SDK 36, Java 17 or newer (Android Studio's bundled JDK is suitable), and Gradle 9.1.0 via the included wrapper.

Windows terminal checks:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
.\gradlew.bat connectedDebugAndroidTest
```

The second command requires a running emulator or connected Android device. The app supports Android 8.0 (API 26) and newer.

---

## 7. Development Process

### Phase 1 – Plan
- [ ] Sketch screens and sitemap
- [ ] Decide intent keys and data class
- [ ] Draft the privacy statement
- [ ] Create Git repository

### Phase 2 – Code (test after each screen)
- [ ] Start page + consent checkbox
- [ ] Profile page + validation
- [ ] DOB picker + age + system date
- [ ] Category page
- [ ] Criteria page
- [ ] Listings page (sample data + filtering)
- [ ] Summary page + Edit buttons
- [ ] Progress bar, Back/Next on all pages
- [ ] FAB email + external links
- [ ] Toast/Snackbar messages and error handling
- [ ] "Delete my data"

### Phase 3 – Screenshots
Split-screen (code + running app), **time and date visible**.
- [ ] Each page (input, navigation, summary)
- [ ] Start page: checkbox unticked, then ticked
- [ ] Error messages (empty field, bad email, bad phone)
- [ ] Age auto-calculated
- [ ] Listings generated from selections
- [ ] Edit button returning to the correct page
- [ ] External website opening
- [ ] FAB opening the email app
- [ ] Git commit history

### Phase 4 – Report (single Word file)
- [ ] Assignment cover page
- [ ] Title page (app title, customer details, registration date from system date)
- [ ] Introduction
- [ ] Features, sitemap, data-flow diagram
- [ ] User manual with screenshots
- [ ] Code snippets (intent passing, data handling, with comments)
- [ ] External connectivity (links + email)
- [ ] GDPR and APPs compliance
- [ ] Challenges
- [ ] Reflection
- [ ] Conclusion, improvements, future enhancements
- [ ] Version control section
- [ ] 6–8 Harvard references with in-text citations

### Phase 5 – Export and Submit
- [ ] Export source code from Android Studio as a **.zip**
- [ ] Upload the zip to the Moodle source-file section
- [ ] Upload the Word report

### Phase 6 – Demo
- [ ] Demonstrate the app to the tutor in Android Studio
- [ ] Be ready to explain intents, validation, and privacy features

---

## 8. Version Control

- Tool: Git (_GitHub / local_)
- Commit after each completed screen with a clear message, e.g. `Add profile validation`
- Repository link: https://github.com/AhmedIshitakSarker/HarbourHomes

---

## 9. References (Harvard)

Starting points from the subject outline:
- Smyth, N. (2025) *Android Studio Meerkat Essentials – Java Edition*. Payload Media.
- Office of the Australian Information Commissioner, *Australian Privacy Principles*. https://www.oaic.gov.au/privacy/australian-privacy-principles
- Android Developers, official documentation. https://developer.android.com/
- GDPR official regulation text
- ACSC guidelines for software development

_Add at least 6–8 references in total._

---

## 10. Implementation Notes

- This is an offline student demo. Listings and agency contact details are fictional. The property images are bundled illustrations.
- Buy and Sell show sale listings; Sell means comparing similar homes, not publishing a property. Rent uses weekly prices. Changing category clears the previous budget.
- Address and licence fields are optional. Research, partner and advertising preferences are separate and off by default.
- Customer details exist only during the current app process. There is no database, customer file, analytics or network permission. The ephemeral encryption key is never saved; process death resets the session.
- Rotation preserves entered form values through encrypted saved state. Cancel discards edits. Changing search filters invalidates the old property selection.
- Delete rotates the encryption key and clears the activity task. Old Intent and saved-state payloads can no longer be decrypted.
- Website links and the email launcher send no customer details. The email address uses the reserved `.example` domain; no email is sent automatically.
- Java unit tests cover validation, ages, ranges and filtering. Device tests cover the full journey, editing, deletion, rotation and encryption integrity.
- Report, submission screenshots and tutor demonstration remain separate assessment tasks.


- Use only fictitious or test data, never real personal details.
- All work must be your own; reference every outside source.
- Late penalty: 5% of marks per calendar day unless an extension is approved.
