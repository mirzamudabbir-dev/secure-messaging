# Secure Messaging E2E Chat

A full-stack, zero-knowledge End-to-End (E2E) encrypted chat application.

## Features
- **E2E Encryption**: Messages are encrypted locally on the client before being transmitted.
- **Challenge-Response Auth**: Passwordless authentication using Elliptic Curve Cryptography (ECDSA P-256).
- **Real-Time Communication**: Built on WebSocket and STOMP protocols.
- **Spring Boot Backend**: Robust tracking of user sessions and message routing.
- **Dockerized Infrastructure**: Ships with Postgres DB and Redis Message Broker.

## Tech Stack
- **Backend**: Java 21, Spring Boot, Spring Security, Spring WebSockets, PostgreSQL, Redis.
- **Frontend**: Vanilla HTML/JS with WebCrypto API and StompJS.
- **Deployment**: Docker, Docker Compose, Nginx.

## Running Locally
1. Ensure Docker and Docker Compose are installed on your machine.
2. Clone this repository.
3. Run the following command in the root directory:
   ```bash
   docker-compose up -d --build
   ```
4. Access the web client at `http://localhost`.
