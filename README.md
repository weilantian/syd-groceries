# SydCars used cars trading platform

## Prerequisites
To start the backend service, please making sure the production/development environment has docker installed.

The things **required** to run the software
- Docker
- Docker Compose (please make sure that the docker-compose command works properly)

The things **need to be turned off** while running the software
- Postgres database that occupies port **5432** 
- Other application occupies the port **8080** and **8081**

The things that are magically **not required** to run our software
- Postgres Server
- Java
- JDK
- Gradle


## Steps to start the backend services

### 1. Configuration
There is no need for extra configurations.
### 2. Populate the database
Our application auto populates it self via starting scripts.
### 3. Start the docker compose stack

Just run the following command, and it will:
- Compile the spring applications to docker images
- Populate the databases
- Start RabbitMQ and Nginx
- Ready to Go for testing
```bash
docker-compose up -d --build
```

If the above script doesn't work, try
```bash
docker compose up -d --build
```

## Steps to start the frontend services

### 1. Navigate to the frontend code folder
```bash
cd frontend
```

### 2. Install dependencies via npm
```bash
npm install
```

### 3. Start the frontend development server
```bash
npm run start
```

If you are on a unix based environment (including MacOS), please utilize the following command.
```bash
npm run start:unix
```

The frontend service should be ready, accessible via
http://localhost:3000