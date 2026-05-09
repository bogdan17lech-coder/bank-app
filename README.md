Banking REST API
Pet project — banking app with Spring Boot. Wanted to practice JWT auth and working with transactions properly.
Stack

Java 17
Spring Boot 3
Spring Security + JWT
PostgreSQL
Docker
Swagger

How to run
bashdocker-compose up --build
Then open http://localhost:8080/swagger-ui.html
What's inside

Register / login with JWT token
Create bank accounts
Transfer money between accounts
Transaction history
Admin can see all accounts and transactions

Endpoints
Auth

POST /api/auth/register
POST /api/auth/login

Accounts

POST /api/accounts
GET /api/accounts
GET /api/accounts/{id}

Transactions

POST /api/transactions/transfer
GET /api/transactions/history/{accountNumber}

Admin only

GET /api/admin/accounts
GET /api/admin/transactions

Notes
Transfers use @Transactional so money doesn't disappear if something goes wrong. Passwords are hashed with BCrypt.