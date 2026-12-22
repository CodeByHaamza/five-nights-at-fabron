.PHONY: up down test build logs clean

up:
	docker compose up --build -d --wait

down:
	docker compose down

logs:
	docker compose logs -f

test:
	node --test frontend/tests/*.test.js
	cd backend && ./mvnw test

build:
	cd backend && ./mvnw package -DskipTests

clean:
	cd backend && ./mvnw clean
