# 🏥 Smart Hospital Appointment Management System

## 📌 Project Overview

The **Smart Hospital Appointment Management System** is a console-based Java application designed to simplify hospital operations by managing doctors, patients, appointments, and hospital analytics.

The application allows hospital staff to view doctor details, search patients, book and cancel appointments, manage appointment schedules, and generate hospital reports.

This project is developed using Core Java and modern Java programming features.

## 🎯 Objectives

- Manage doctor and patient information.
- Simplify the appointment booking process.
- Prevent duplicate appointment bookings.
- Maintain appointment records and status.
- Generate hospital analytics and revenue reports.
- Perform asynchronous report generation.

## 🚀 Features

### Module 1: Doctor & Patient Management
- Display all available doctors.
- Search doctors by specialization.
- Search patients using Patient ID.
- Filter doctors with consultation fees above ₹600.
- Sort doctors by consultation fees.
- Store predefined records using `List.of()` and `Map.of()`.

### Module 2: Appointment Booking & Management
- Book appointments using Patient ID and Doctor ID.
- Automatically calculate consultation fees.
- Search appointments using Appointment ID.
- Display all appointments.
- Cancel existing appointments.
- Display today's appointments.
- Prevent duplicate bookings for the same doctor, date, and time.
- Handle invalid IDs using Optional.

### Module 3: Hospital Analytics & Async Reports
- Calculate total appointments.
- Count booked and cancelled appointments.
- Calculate total revenue from booked appointments.
- Identify the doctor with the highest number of appointments.
- Group appointments doctor-wise.
- Generate reports asynchronously using Java concurrency features.

## 🛠️ Technologies Used

- **Programming Language:** Java
- **Build Tool:** Maven
- **IDE:** IntelliJ IDEA
- **Version Control:** Git & GitHub

## 💡 Java Concepts Used

- Records
- Lambda Expressions
- Functional Interfaces: Predicate, Function, Consumer and Supplier
- Method References
- Stream API and Collectors API
- Optional
- LocalDate and LocalTime
- Switch Expressions
- Sealed Interfaces and Pattern Matching
- Callable and Future
- ExecutorService
- CompletableFuture
- thenApply() and thenAccept()
- Text Blocks and var

## 📂 Project Structure

```text
Smart-Hospital-Appointment-Management-System/
│
├── src/
│   └── main/
│       └── java/
│           └── org/
│               └── example/
│                   └── Main.java
│
├── pom.xml
├── .gitignore
└── README.md
```

## ▶️ How to Run the Project

1. Clone the repository:

```bash
git clone https://github.com/Soumya-gi-code/Smart-Hospital-Appointment-Management-System.git
```

2. Open the project in IntelliJ IDEA.

3. Ensure Java 17 or later is configured.

4. Allow Maven to download and resolve project dependencies.

5. Open `Main.java`.

6. Run the `main()` method.

## 📋 Application Menu

```text
=====================================
   HOSPITAL APPOINTMENT MANAGEMENT
=====================================

1. Display All Doctors
2. Search Doctor By Specialization
3. Search Patient By ID
4. Book Appointment
5. Display All Appointments
6. Search Appointment By ID
7. Cancel Appointment
8. Display Today's Appointments
9. Generate Hospital Report
10. Generate Async Report
11. Exit

Enter Your Choice:
```

## 🎓 Learning Outcomes

Through this project, I aim to strengthen my understanding of:

- Object-Oriented Programming in Java.
- Modern Java features and functional programming.
- Stream-based data processing.
- Exception and optional handling.
- Multithreading and asynchronous programming.
- Maven project management.
- Git and GitHub version control.

## 👩‍💻 Author

**Soumya Raghuwanshi**

B.Tech – Computer Science and Engineering (Data Science)

GitHub: [Soumya-gi-code](https://github.com/Soumya-gi-code)

---

*Developed as part of the Smart Hospital Appointment Management System Java Assessment.*