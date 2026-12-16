# AutoSalvage

A small used-car marketplace with seller-managed listings and inspection requests. Built as a readable student project with Java 21, Spring Boot, PostgreSQL, React, and Vite.

## Build stages

1. Project foundation and local configuration
2. Car listings and marketplace search
3. Session authentication and user accounts
4. Inspection booking rules and buyer dashboard
5. Seller inspection decisions and listing lifecycle
6. Marketplace interface and responsive styling
7. Setup guide, sample data, and final verification

Each stage is developed on a short-lived branch and merged into `main`.

## Run locally

Install Java 21, Node.js, and PostgreSQL. Create a database named `autosalvage` and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in `backend/.env` or your shell. Start the API with `cd backend; .\mvnw spring-boot:run` and the UI with `cd frontend; npm install; npm run dev`.

The Vite development server proxies `/api` to Spring Boot. Open the URL shown by Vite.
