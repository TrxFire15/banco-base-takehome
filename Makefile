.PHONY: up down logs ps rebuild clean

up:
	docker compose up --build

upd:
	docker compose up --build -d

down:
	docker compose down

logs:
	docker compose logs -f

ps:
	docker compose ps

rebuild:
	docker compose up --build --force-recreate

clean:
	docker compose down -v
