# On-Demand Car Wash Platform

![Microservices](https://img.shields.io/badge/Architecture-Microservices-blue)
![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot-green)
![React](https://img.shields.io/badge/Frontend-React-red)

A full-stack microservices-based car wash platform connecting customers with professional washers.

## Table of Contents
1. [Features](#features)
2. [Architecture](#architecture)
3. [Tech Stack](#tech-stack)
4. [Installation](#installation)
5. [Configuration](#configuration)
6. [API Documentation](#api-documentation)
7. [Contributing](#contributing)

## Features

### User Roles
- **Customers**: Book, track, and rate washes
- **Washers**: Accept/reject jobs, manage availability
- **Admins**: Dashboard, analytics, user management

### Core Functionality
- Multi-step car wash booking
- Real-time scheduling
- Secure payments (Braintree/PayPal)
- Notifications (Email/SMS)
- Rating and review system

## Architecture

```mermaid
graph TD
    A[React Frontend] --> B[API Gateway]
    B --> C[Authentication Service]
    B --> D[Admin Service]
    B --> E[Customer Service]
    B --> F[Car Service]
    B --> G[Washer Service]
    B --> H[Order Service]
    B --> I[Payment Service]
    B --> J[Notification Service]
    C --> K[(MySQL)]
    D --> K
    E --> K
    F --> K
    G --> K
    H --> K
    I --> K
    J --> K
```

## Tech Stack

| Component | Technology |
|-----------|------------|
| Frontend | React 18, Tailwind CSS / Bootstrap 5 |
| Backend | Spring Boot, Spring Cloud Gateway |
| Authentication | JWT, Spring Security |
| Database | MySQL (for all services) |
| Messaging | RabbitMQ |
| Payments | Braintree SDK |
| Monitoring | Spring Boot Admin, Prometheus |
| Deployment | Docker, Docker Compose |

## Installation

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 16+
- Docker 20.10+

### Setup
1. Clone the repository:
```bash
git clone https://github.com/<your-username>/on-demand-carwash-platform.git
cd on-demand-carwash-platform
```

2. Start infrastructure services:
```bash
docker-compose -f docker/docker-compose-infra.yml up -d
```

3. Build all microservices:
```bash
./build-all.sh
```

4. Run all services:
```bash
./start-all.sh
```

### Start React Frontend
```bash
cd frontend
npm install
npm start
```

Make sure the proxy setting in your React app's `package.json` points to your API gateway:
```json
"proxy": "http://localhost:8080"
```

## Configuration

Each microservice contains an `application.yml` or `application.properties` for configuration.

Update the following as needed:
- Database credentials
- JWT secret keys
- Braintree API keys
- RabbitMQ broker settings
- Notification SMTP or SMS gateway details

## API Documentation

Swagger UI available at:
```
http://localhost:<SERVICE_PORT>/swagger-ui/index.html
```

## Contributing

We welcome contributions! Please follow these steps:

```bash
# Create a feature branch
git checkout -b feature/<your-feature-name>

# Commit changes
git commit -m "feat: <feature description>"

# Push to origin
git push origin feature/<your-feature-name>
```

Open a pull request and follow the code style guidelines.

See [CONTRIBUTING.md](CONTRIBUTING.md) for detailed guidelines.

## License

MIT License - See [LICENSE](LICENSE) file for details
