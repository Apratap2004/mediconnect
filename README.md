# MediConnect

A web-based healthcare management system where patients book doctor appointments and keep their reports in one place, doctors manage their schedule, and an administrator oversees users, inventory and statistics.

> Team project and i happy to share i lead the project with the group of (4 members), built as a BCA minor project at Goel Institute of Higher Studies, Lucknow (University of Lucknow). This is a demo: it uses sample data and must not be used for real medical information.

**Live demo:** https://mediconnect-vqqp.onrender.com/

## Features

**Patient**
- Register, log in, reset a forgotten password through an emailed link
- Book appointments by choosing a doctor, date and time (double bookings are blocked)
- Cancel appointments and track their status (Pending, Approved, Completed, Cancelled)
- Upload, download and delete medical files (PDF, PNG, JPG)
- Rate a doctor after a completed visit
- Contact form

**Doctor**
- Personal schedule with daily counts
- Approve, complete or cancel appointments (only valid status changes are accepted)
- View files shared by patients who have an active appointment with them

**Admin**
- Dashboard with totals and Chart.js graphs (appointments by status and by doctor, inventory spending)
- Add doctor accounts, view all users, appointments, feedback and contact messages
- Inventory and expenses: add, edit and delete items

## Tech stack

Java 25, Spring Boot 4 (MVC, Data JPA, Security), Thymeleaf, Bootstrap 5, Chart.js, PostgreSQL, Hibernate, Maven, Docker.

## Security measures

- Passwords are stored as BCrypt hashes
- CSRF protection on every form (Spring Security)
- Role checks on every page, plus ownership checks (a patient can only open their own files and appointments, a doctor only their own patients)
- Login throttling: 5 wrong passwords block an email for 15 minutes
- Password reset tokens are random, stored only as a hash, expire in 30 minutes and work once
- Uploaded files are checked by their real content (not their name), limited to 3 MB, and always downloaded as attachments
- Content-Security-Policy and other security headers, HttpOnly and SameSite session cookies
- A database index that refuses two active bookings for the same doctor, date and time

## Project structure

```
src/main/java/com/example/mediconnect   controllers, entities, repositories, security
src/main/resources/templates            Thymeleaf pages (admin pages in templates/admin)
src/main/resources/static               CSS, JavaScript, images
Dockerfile                              builds and runs the app in a container
```

Architecture: browser, Spring controller, repository (JPA/Hibernate), PostgreSQL, and back to the browser through Thymeleaf.

## Run it on your computer

You need JDK 25 and PostgreSQL. Create an empty database named `mediconnect`, then in PowerShell:

```powershell
$env:DB_PASSWORD='your-postgres-password'
.\mvnw clean spring-boot:run
```

Open http://localhost:8080. On the first start the console prints a login for an admin account (`admin@demo.local`) and a demo doctor (`doctor@demo.local`). Patients register themselves.

Run the automatic tests with `.\mvnw test`.

## Settings (environment variables)

| Name | Purpose |
| --- | --- |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Database connection |
| `ADMIN_PASSWORD` | Password for the admin account (12+ characters) |
| `DOCTOR_PASSWORD` | Password for the demo doctor account (12+ characters) |
| `COOKIE_SECURE` | Set to `true` when the site runs on https |
| `APP_BASE_URL` | Public address of the site, used in reset emails |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, `MAIL_FROM` | Email sending (optional) |

## Deploy

The included `Dockerfile` builds the app. It was deployed with a free PostgreSQL database on Neon and a Docker web service on Render. Never commit passwords: every secret above is set as an environment variable on the host.

## Screenshots

_Add 3 or 4 screenshots here (home page, patient dashboard, doctor schedule, admin dashboard)._

## My contribution
## My Contribution
MediConnect started as a 4-member team project. I later extended and deployed it on my own.

- Added JUnit tests
- Prevented double bookings with a database unique index
- Containerised the app with Docker
- Deployed it on Render with a Neon PostgreSQL database
- - Added BCrypt password hashing, CSRF protection, login rate limiting and content-checked uploads

_Write 3 or 4 lines about the parts you built or worked on in the team._

## Known limits and future scope

- On a free host the first request after a quiet period is slow, and data lives in the free database plan
- Files are stored in the database to survive restarts; very large or many files would need object storage
- Ideas: mobile app, e-prescriptions, video consultation, appointment reminders by SMS or email
