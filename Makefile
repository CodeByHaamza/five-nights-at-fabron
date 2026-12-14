.PHONY: up down test build logs clean

up:
	docker compose up --build -d

down:
	docker compose down

logs:
	docker compose logs -f

test:
	cd backend && ./mvnw test

build:
	cd backend && ./mvnw package -DskipTests

clean:
	cd backend && ./mvnw clean
