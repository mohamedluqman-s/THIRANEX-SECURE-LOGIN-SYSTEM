# Secure Login System — Thiranex Final Internship Project

A production-structured, cybersecurity-focused Java web application built with **Java 17**, **Jakarta Servlets**, **JSP**, **MySQL 8**, **BCrypt**, **HikariCP**, **ZXing**, and **Apache Tomcat 10.1**.

---
# THIRANEX – Secure Login System

<escape>🚀 **Live Application:** [Open THIRANEX Secure Login System](https://thiranex-secure-login-system.onrender.com/login)</escape>

**GitHub Repository:** https://github.com/mohamedluqman-s/THIRANEX-SECURE-LOGIN-SYSTEM



## Project Overview

The **Secure Login System** (`Thiranex SecureAuth`) is a full-stack authentication and identity-management web application designed to defend against common web and credential attacks (credential stuffing, brute-force login, SQL injection, CSRF, XSS, session fixation, and token leakage).

---

## Key Features

- **User Registration (`/register`)**: Full name, email, username, password, and confirmation with strict server-side validation, duplicate email/username prevention, and BCrypt hashing (cost factor 12).
- **Secure Login (`/login`)**: Email or username sign-in, Show/Hide password toggle, generic authentication errors, brute-force throttling (5 failed attempts per 15-minute window), and session ID rotation (`HttpServletRequest.changeSessionId()`).
- **Protected User Dashboard (`/dashboard`)**: Enforced by `AuthFilter`, displays user profile, account creation & last-login timestamps, security status, password management, and 2FA controls.
- **Two-Factor Authentication (`/security-2fa`, `/verify-2fa`)**: Full RFC 6238 TOTP implementation with `SecureRandom` 160-bit Base32 secrets, server-side ZXing PNG QR code generation (`otpauth://`), Google Authenticator compatibility, `±1` time-step (`±30s`) tolerance, and password-confirmed disablement.
- **Change Password (`/change-password`)**: Verifies current password via BCrypt, enforces strong password policy, updates hash, revokes Remember-Me tokens, and rotates the active session ID.
- **Forgot & Reset Password (`/forgot-password`, `/reset-password`)**: Generates cryptographically random single-use reset tokens, stores only SHA-256 hashes in MySQL with 15-minute expiry, and never reveals whether an email is registered. Includes a clearly labeled development-only testing link when `app.devMode=true`.
- **Secure Remember-Me**: Uses the Selector + SHA-256 Hashed Validator pattern in MySQL with `HttpOnly`, `SameSite=Lax` cookies and validator rotation on every use.
- **CSRF, XSS & Header Protection**: Synchronizer Token Pattern (`CsrfFilter`) on all `POST` requests, JSTL `<c:out>` output escaping, and defensive HTTP headers (`Content-Security-Policy`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Cache-Control: no-store`).

---

## Architecture

```
Browser (HTML5 / CSS3 / Bootstrap 5 / JS)
   │
   ▼
SecurityHeadersFilter ──► CsrfFilter ──► AuthFilter (Protected Routes)
                                              │
                                              ▼
                                    Jakarta Servlets (Controller)
                                              │
                                              ▼
                                    DAO Layer (PreparedStatement)
                                              │
                                              ▼
                               HikariCP Pool (DBConnection) ──► MySQL 8
```

---

## Technologies Used

- **Backend**: Java 17, Jakarta Servlet API 6.0, Jakarta JSP 3.1, JSTL 3.0
- **Frontend**: HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons
- **Database**: MySQL 8, HikariCP 5.1.0, MySQL Connector/J 8.4.0
- **Security & 2FA**: jBCrypt 0.4, `SecureRandom`, SHA-256, RFC 6238 TOTP (HMAC-SHA1), Google ZXing 3.5.3
- **Server & Build**: Apache Tomcat 10.1, Apache Maven, JUnit 5.10.2, Mockito 5.11.0

---

## Project Folder Structure

```text
Secure-Login-System/
├── database.sql
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/thiranex/auth/
    │   │   ├── dao/          # UserDAO, LoginAttemptDAO, PasswordResetDAO, RememberTokenDAO
    │   │   ├── filter/       # SecurityHeadersFilter, CsrfFilter, AuthFilter
    │   │   ├── listener/     # AppContextListener
    │   │   ├── model/        # User, PasswordResetToken, RememberToken
    │   │   ├── servlet/      # Home, Register, Login, Verify2FA, Dashboard, ChangePassword,
    │   │   │                 # ForgotPassword, ResetPassword, TwoFactorSetup, Logout
    │   │   └── util/         # DBConnection, PasswordUtil, ValidationUtil, CsrfUtil,
    │   │                     # TokenUtil, TotpUtil, QrCodeUtil, RememberMeHelper
    │   ├── resources/
    │   │   └── db.properties.example
    │   └── webapp/
    │       ├── assets/       # css/style.css, js/app.js
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── views/    # JSP pages & fragments/
    └── test/java/com/thiranex/auth/
        ├── filter/           # SecurityFiltersTest
        └── util/             # DatabaseConnectivityTest, PasswordUtilTest,
                              # TokenAndCsrfTest, TotpUtilTest, ValidationUtilTest
```

---

## System Requirements

- JDK 17+
- Apache Maven 3.8+
- MySQL Server 8.0+
- Apache Tomcat 10.1+ (or use the built-in Maven `tomcat` Cargo profile)

---

## Database Setup

1. Start MySQL Server 8.0.
2. Execute [`database.sql`](database.sql) in MySQL Workbench or CLI:
   ```bash
   mysql -u root -p < database.sql
   ```
   This creates the `secure_login_system` schema and the `users`, `password_reset_tokens`, `login_attempts`, and `remember_tokens` tables.
3. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set your local MySQL credentials (or provide `DB_URL`, `DB_USER`, `DB_PASSWORD`, `APP_DEV_MODE` environment variables):
   ```properties
   db.url=jdbc:mysql://localhost:3306/secure_login_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.user=root
   db.password=YOUR_LOCAL_PASSWORD
   app.devMode=true
   ```
   > `src/main/resources/db.properties` is excluded in `.gitignore` so credentials are never committed.

---

## Build & Run Instructions

### 1. Build WAR and Run Automated Tests
```bash
mvn clean package
```
Output: `target/secure-login-system.war`

### 2. Run on Apache Tomcat 10.1
- **Quick Run (Maven Cargo Profile)**:
  ```bash
  mvn -Ptomcat clean package cargo:run
  ```
- **Manual Tomcat 10.1 Deployment**:
  1. Copy `target/secure-login-system.war` into `<TOMCAT_HOME>/webapps/`.
  2. Start Tomcat (`startup.bat` on Windows / `startup.sh` on Linux/macOS).

**Application URL:** `http://localhost:8080/secure-login-system/`

---

## Security Implementations

| Threat | Defense Implemented |
| :--- | :--- |
| Password Compromise | BCrypt (cost factor 12) with per-user random salt; password strength policy enforced |
| SQL Injection | Parameterized `PreparedStatement` across 100% of DAO queries |
| Brute-Force Attacks | `login_attempts` tracking with 5 failed attempts / 15-minute lockout |
| CSRF | Per-session `SecureRandom` token validated via `MessageDigest.isEqual` on all `POST` requests |
| Session Fixation / Hijacking | `changeSessionId()` on authentication, `HttpOnly` cookies, 30-minute session timeout |
| XSS / Clickjacking | JSTL `<c:out>` escaping, `Content-Security-Policy`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff` |
| Token & Secret Leakage | Only SHA-256 hashes stored for reset & remember-me tokens; TOTP secrets never logged |

---

## Testing Results

### Automated Unit & Integration Suite (`mvn clean package`)
**14/14 tests passed, 0 failures, 0 skipped**:
- `SecurityFiltersTest` (3/3): Unauthenticated redirect, CSRF `403` rejection, defensive HTTP headers.
- `DatabaseConnectivityTest` (1/1): `com.mysql.cj.jdbc.Driver` load, HikariCP connection, `secure_login_system` schema & 4 tables verified.
- `PasswordUtilTest` (2/2): BCrypt `$2a$12$` hashing, random salt uniqueness, strength policy.
- `TokenAndCsrfTest` (2/2): `SecureRandom` tokens, SHA-256 hex digest, CSRF validation.
- `TotpUtilTest` (3/3): RFC 6238 Appendix B SHA-1 test vectors, `±1` step drift tolerance, Base32 round-trip, ZXing PNG QR generation.
- `ValidationUtilTest` (3/3): Email, username, full name, TOTP format, and SQLi-pattern rejection.

### Live End-to-End Verification (Tomcat 10.1.34 + MySQL 8)
- **Mandatory Thiranex Task 4 Checks**: User registration, duplicate email/username prevention, login, invalid credentials & 5-attempt throttling, server-side validation, SQLi rejection, unauthenticated `/dashboard` redirect, `JSESSIONID` rotation, CSRF `403`, and logout all **PASSED**.
- **TOTP 2FA End-to-End Checks (13/13)**: QR code PNG decoding via ZXing (`otpauth://totp/` Google Authenticator format), invalid code rejection on setup and login, 2FA activation only after verification, `/verify-2fa` login challenge, and dashboard access with valid TOTP code all **PASSED**.

---

## Screenshots

*(Add screenshots of Login, Register, Dashboard, and 2FA QR Setup before final portal upload.)*

## Future Enhancements

- Jakarta Mail (SMTP) integration for production password reset email delivery.
- Single-use 2FA backup recovery codes.
- User-facing security audit log in the dashboard.

## Application Screenshots

### Registration Page
![Registration Page](screenshots/registration.png)

### Login Page
![Login Page](screenshots/login.png)
