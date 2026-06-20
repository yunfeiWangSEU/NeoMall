# NeoMall

A full-stack ecommerce platform built with Spring Boot, Next.js, Vue 3, MySQL, Redis, Elasticsearch, RabbitMQ, MinIO, and Docker.

NeoMall is a large-company-style ecommerce starter built as a small monorepo.

## Apps

- `mall-web`: Next.js storefront for customers.
- `mall-admin`: Vue 3 management console for operators.
- `mall-api`: Spring Boot backend API.
- `deploy`: local infrastructure with Docker Compose, MySQL seed data, Redis, Elasticsearch, RabbitMQ, MinIO, and Nginx.

## Local Development

1. Start infrastructure:

```bash
docker compose -f deploy/docker-compose.yml up -d mysql redis elasticsearch rabbitmq minio
```

2. Start the backend from `mall-api`:

```bash
mvn spring-boot:run
```

3. Start the storefront from `mall-web`:

```bash
npm install
npm run dev
```

4. Start the admin console from `mall-admin`:

```bash
npm install
npm run dev
```

## Default Accounts

- Customer: `customer@minimall.dev` / `password123`
- Admin: `admin@minimall.dev` / `admin123`

The seed passwords use BCrypt hashes and are initialized by `deploy/mysql/init.sql`.
On backend startup, `DefaultAccountInitializer` also re-syncs these two passwords with Spring Security's BCrypt encoder.

## Ports

- Storefront: http://localhost:3000
- Admin console: http://localhost:5173
- API: http://localhost:8088
- Swagger UI: http://localhost:8088/swagger-ui.html
- RabbitMQ management: http://localhost:15672
- MinIO console: http://localhost:9001
- Elasticsearch: http://localhost:9200

## Verification Commands

```bash
cd mall-web
npm install
npm run build
npm audit --audit-level=high

cd ../mall-admin
npm install
npm run build
npm audit --audit-level=high
```

The backend requires JDK 17 and Maven. Infrastructure startup requires Docker.
