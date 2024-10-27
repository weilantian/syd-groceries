# SydGroceries shopping platform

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
- Start RabbitMQ and Load Balencer
- Ready to Go for testing
- Build and start the frontend


```bash
docker-compose up -d --build
```

If the above script doesn't work, try
```bash
docker compose up -d --build
```

### 4. Preview the frontend application

The fronted application should be ready to access via http://localhost:3000

The following test user detail can be used for testing:
```
username: customer
password: COMP5348
```

The following restful services will start to accepting traffic.
- Store - http://localhost:8000
- Bank - http://localhost:8081

To view the api documentation, access
http://localhost:8080/swagger-ui/index.html#/
