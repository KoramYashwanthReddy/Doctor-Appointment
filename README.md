# Doc JeevaCare

Doc JeevaCare is a Spring Boot-based doctor appointment management system designed for patient booking, doctor scheduling, secure JWT authentication, payment confirmation, and admin control. The system combines a backend API, role-based security, static web pages, and notification workflows for a complete appointment lifecycle.

## Project Overview

This project provides a full-stack-style appointment management workflow with:

- Patient registration and login
- Doctor discovery and specialization-based suggestions
- Appointment booking, approval, cancellation, rescheduling, and completion
- Doctor schedule creation, shifts, and break management
- Payment flow with Razorpay integration
- Refund handling and invoice generation
- Medical record upload and download
- Admin dashboard analytics and export features
- Rate limiting, JWT security, and WebSocket support

## Tech Stack

- Java 17
- Spring Boot 3.5.15
- Spring Security
- Spring Data JPA
- MySQL 8
- Maven
- JWT (jjwt)
- Razorpay Java SDK
- Apache POI for Excel export
- iText PDF for PDF export
- Lombok
- WebSocket / STOMP

## Core Features

### 1. Authentication and Authorization
- Secure registration with OTP-based email verification
- Login using email and password
- JWT token generation for authenticated requests
- Role-based access control for `ADMIN`, `DOCTOR`, and `PATIENT`
- Password reset and forgot-password workflow

### 2. Patient Features
- Register a patient account
- Book doctor appointments
- Cancel appointments
- Reschedule appointments
- View appointment and payment history
- Submit doctor reviews
- Download invoices and medical records
- Suggest doctors based on symptoms and filters

### 3. Doctor Features
- Create and manage weekly schedules
- Add shifts and break blocks
- Approve, reject, or complete appointments
- View doctor payment history
- Access doctor analytics and earnings information

### 4. Admin Features
- Manage doctors and hospitals
- View admin dashboard metrics
- Review appointment analytics and monthly revenue
- Export appointment data to Excel and PDF
- View hospital commission analytics
- Process refunds and inspect payment history

### 5. Payment and Refund Features
- Razorpay order creation
- Payment verification
- Webhook-based payment capture processing
- Refund handling
- Payment status tracking

### 6. Notifications and Reports
- Email notifications for registration, login, payment, refund, and appointment updates
- Appointment reporting and analytics
- PDF/Excel export of appointment records
- Medical record upload and secure download

## Project Structure

```text
src/
  main/
    java/com/yashwanth/doctor/
      config/
      controller/
      dto/
      entity/
      enums/
      exception/
      ratelimit/
      repository/
      scheduler/
      security/
      service/
      specification/
      util/
    resources/
      application.properties
      static/
      templates/
```

## Prerequisites

Before running the project, ensure the following are installed:

- Java 17
- Maven 3.9+
- MySQL 8 database server
- An SMTP-enabled Gmail account or SMTP credentials for sending emails
- Razorpay test credentials for payment integration

## Database Setup

1. Create a MySQL database named `doctor_db`.
2. Update the datasource configuration in `src/main/resources/application.properties`.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/doctor_db
spring.datasource.username=root
spring.datasource.password=your_password
```

The application uses Hibernate `ddl-auto=update`, so the tables will be created automatically.

## Application Configuration

The main configuration file is:

- `src/main/resources/application.properties`

Important settings to review:

```properties
server.port=8080
server.servlet.context-path=${SERVER_SERVLET_CONTEXT_PATH:/doctor}

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=yourgmail@gmail.com
spring.mail.password=your_app_password

razorpay.key=${RAZORPAY_KEY_ID:rzp_test_3F8kH8AbCdEfGh}
razorpay.secret=${RAZORPAY_KEY_SECRET:4jK8lMnOpQrStUvWxYz123456}
razorpay.webhook.secret=${RAZORPAY_WEBHOOK_SECRET:whsec_test_1234567890}

app.admin.email=admin@doctor.com
app.admin.password=Admin@1234
```

### Recommended production changes
- Replace the default DB username/password
- Replace Gmail credentials with your real SMTP credentials
- Replace Razorpay test keys with live credentials
- Change the default admin password after first startup

## Default Admin Account

The project seeds a default admin account on startup using the configured values in `application.properties`.

Default values:

- Email: `admin@doctor.com`
- Password: `Admin@1234`

## Running the Application

### Windows

```powershell
./mvnw.cmd clean spring-boot:run
```

### Linux / macOS

```bash
./mvnw clean spring-boot:run
```

### Build the project

```powershell
./mvnw.cmd clean package
```

### Run the built JAR

```powershell
java -jar target/doctor-0.0.1-SNAPSHOT.jar
```

## Accessing the App

After startup, the app is available at:

```text
http://localhost:8080/doctor
```

Static pages such as login, signup, dashboard, and admin dashboard are served from the `static` folder.

## API Overview

### Authentication

```text
POST /api/auth/register
POST /api/auth/register/verify
POST /api/auth/login
POST /api/auth/forgot-password
POST /api/auth/reset-password
```

### Patient APIs

```text
POST /api/patient/book
POST /api/patient/cancel/{id}
POST /api/patient/refund/{paymentId}
GET /api/patient/payments
GET /api/patient/appointments/history
GET /api/patient/payments/history
GET /api/patient/analytics
GET /api/patient/refund-summary
GET /api/patient/payments/{paymentId}/invoice
POST /api/patient/review
POST /api/patient/suggest-doctors
```

### Doctor APIs

```text
GET /api/doctor/doctors
GET /api/doctor/payments
GET /api/doctor/admin/doctors/{id}/analytics
```

### Appointment APIs

```text
POST /api/appointments/book
PATCH /api/patient/appointments/{id}/reschedule
PATCH /api/patient/appointments/{id}/cancel
GET /api/patient/appointments/{id}/history
POST /api/doctor/block
PATCH /api/doctor/appointments/{id}/approve
PATCH /api/doctor/appointments/{id}/reject
PATCH /api/doctor/appointments/{id}/complete
GET /api/admin/appointments
GET /api/admin/appointments/dashboard
GET /api/admin/appointments/analytics
GET /api/admin/appointments/revenue/monthly
GET /api/admin/export/excel
GET /api/admin/export/pdf
GET /api/earnings/{doctorName}/full
GET /api/doctor/slots
```

### Admin APIs

```text
GET /api/admin/dashboard
GET /api/admin/analytics
GET /api/admin/revenue/monthly
GET /api/admin/analytics/hospital
POST /api/admin/doctor
GET /api/admin/doctors
POST /api/admin/hospital
GET /api/admin/hospitals
GET /api/admin/earnings/{doctorName}/full
POST /api/admin/refund/{paymentId}
GET /api/admin/payments
GET /api/admin/refunds/{paymentId}
```

### Payment APIs

```text
POST /api/payment/create/{appointmentId}
POST /api/payment/verify
POST /api/payment/refund
POST /api/payment/webhook
```

### Medical Records

```text
POST /api/medical-records/upload
GET /api/medical-records/{id}
```

## Security Model

The application uses Spring Security with JWT and stateless sessions.

- Public routes: authentication and static HTML files
- Protected routes are restricted using role-based rules
- All API requests require a valid JWT for protected endpoints
- Rate limiting is configured through `app.rate-limit.*`

## WebSocket Support

The project enables STOMP WebSocket messaging with a broker endpoint:

```text
/ws
```

This can be used for live notifications or real-time updates.

## Notes and Known Behavior

- The app currently expects a MySQL database to be running locally.
- The `spring.mail.*` settings must be configured for account-related emails to work properly.
- Razorpay integration requires valid credentials to process real payments.
- The default frontend URL is configured as `http://localhost:8080/doctor`.
- If port `8080` is already occupied, either stop the existing process or change `server.port` in `application.properties`.

## Troubleshooting

### Port already in use

If startup fails with `Web server failed to start. Port 8080 was already in use`, run:

```powershell
netstat -ano | findstr :8080
```

Then stop the process or change the application port.

### Database connection issues

Verify that:
- MySQL is running
- The database `doctor_db` exists
- The credentials in `application.properties` are correct

### Email sending issues

The registration and reset flows fall back to local safe behavior, but to fully enable email delivery:
- update `spring.mail.username`
- use an app password for Gmail
- ensure the SMTP settings are correct

## Suggested Next Steps

- Replace demo credentials with secure environment variables
- Add a real frontend client for the dashboard flows
- Add integration tests for payment and appointment scenarios
- Harden production security settings and secret management

## License

This project currently does not declare a public license in the repository metadata.
