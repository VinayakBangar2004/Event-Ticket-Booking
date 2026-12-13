# AI Prompts – Gather Event Ticket Booking System

## 1. Project Initialization
**Prompt:**

Act as a senior full-stack developer. Create a complete Event Ticket Booking System named "Gather". Use Spring Boot 3, Java, MySQL for the backend and React, TypeScript, Vite, and Tailwind CSS for the frontend. Establish a clean, scalable folder structure and follow industry-standard coding practices.

## 2. Database Design
**Prompt:**

Design the MySQL database schema for an Event Ticket Booking System. Include Users, Events, Bookings, and related entities. Define primary keys, foreign keys, relationships, constraints, and appropriate indexes. Create database migration scripts using Flyway.

## 3. User Registration
**Prompt:**

Implement user registration in Spring Boot. Include request validation, password hashing using BCrypt, duplicate email validation, DTOs, service layer, repository layer, and appropriate REST API responses. Write unit tests for registration functionality.

## 4. JWT Authentication
**Prompt:**

Implement secure JWT-based authentication using Spring Security. Include login, token generation, token validation, authentication filters, role-based authorization, and protected endpoints. Store all sensitive configuration in environment variables.

## 5. Event Management
**Prompt:**

Implement complete Event Management APIs. Users with organizer permissions should be able to create, update, delete, and publish events. Include event name, description, venue, category, date, ticket price, capacity, and optional image URL. Add validation and automated tests.

## 6. Event Listing and Search
**Prompt:**

Build event listing and search functionality. Allow users to browse published events, filter by category, search by event name, and view event details. Implement pagination and sorting in the backend and connect the APIs to the React frontend.

## 7. Ticket Booking
**Prompt:**

Implement a secure ticket booking workflow. Authenticated users should be able to book tickets for published events. Validate ticket availability, prevent overbooking, calculate the total amount, and maintain booking status. Use database transactions and appropriate locking to prevent concurrent booking issues.

## 8. React Frontend Development
**Prompt:**

Build a modern, responsive frontend for the Gather Event Ticket Booking System using React, TypeScript, Vite, and Tailwind CSS. Create Home, Events, Login, Register, and Event Details pages. Use reusable components, responsive layouts, form validation, loading states, and error handling.

## 9. Testing and Bug Fixing
**Prompt:**

Review the complete Event Ticket Booking System backend and frontend. Identify bugs, security issues, validation gaps, and missing test cases. Write unit and integration tests. Run the available test suites and fix issues without breaking existing functionality.

## 10. Final Project Review and Documentation
**Prompt:**

Perform a final review of the complete Gather Event Ticket Booking System. Verify backend APIs, frontend integration, authentication, event management, and ticket booking workflows. Update README.md with project overview, technology stack, prerequisites, environment configuration, database setup, installation instructions, API documentation, and testing instructions. Do not invent features that are not implemented.
