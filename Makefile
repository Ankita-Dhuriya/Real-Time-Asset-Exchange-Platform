# Make implementation placeholder: Makefile
SHELL := /bin/bash

.DEFAULT_GOAL := help

PROJECT_NAME := real-time-asset-exchange

DOCKER_COMPOSE := docker compose

.PHONY: help
help:
	@printf "\n"
	@printf "Real-Time Asset Exchange\n"
	@printf "========================\n\n"
	@printf "Available targets:\n\n"
	@printf "  make setup             Prepare the local development environment\n"
	@printf "  make up                Start local infrastructure\n"
	@printf "  make down              Stop local infrastructure\n"
	@printf "  make down-clean        Stop infrastructure and remove volumes\n"
	@printf "  make ps                Show container status\n"
	@printf "  make logs              Follow infrastructure logs\n"
	@printf "  make logs SERVICE=x    Follow logs for a specific service\n"
	@printf "  make build             Build Docker images\n"
	@printf "  make restart           Restart local infrastructure\n"
	@printf "  make health            Run local dependency health checks\n"
	@printf "  make clean             Remove local generated artifacts\n"
	@printf "  make format-check      Validate repository formatting\n"
	@printf "  make git-status        Show Git working tree status\n"
	@printf "\n"

.PHONY: setup
setup:
	@echo "Preparing local development environment..."
	@test -f .env || cp .env.example .env
	@echo "Environment file ready: .env"
	@echo "Run 'make up' to start local infrastructure."

.PHONY: up
up:
	$(DOCKER_COMPOSE) up -d

.PHONY: down
down:
	$(DOCKER_COMPOSE) down

.PHONY: down-clean
down-clean:
	$(DOCKER_COMPOSE) down -v --remove-orphans

.PHONY: ps
ps:
	$(DOCKER_COMPOSE) ps

.PHONY: logs
logs:
	$(DOCKER_COMPOSE) logs -f $(SERVICE)

.PHONY: build
build:
	$(DOCKER_COMPOSE) build

.PHONY: restart
restart:
	$(DOCKER_COMPOSE) restart

.PHONY: health
health:
	@echo "Checking local infrastructure..."
	@$(DOCKER_COMPOSE) ps
	@echo ""
	@echo "PostgreSQL:"
	@$(DOCKER_COMPOSE) exec -T postgres pg_isready -U "$${POSTGRES_USER:-assetexchange}" -d "$${POSTGRES_DB:-asset_exchange}" || true
	@echo ""
	@echo "Redis:"
	@$(DOCKER_COMPOSE) exec -T redis redis-cli ping || true
	@echo ""
	@echo "Kafka:"
	@$(DOCKER_COMPOSE) exec -T kafka kafka-topics.sh --bootstrap-server "$${KAFKA_INTERNAL_BOOTSTRAP_SERVERS:-kafka:9092}" --list >/dev/null 2>&1 \
		&& echo "Kafka: OK" \
		|| echo "Kafka: NOT READY"
	@echo ""
	@echo "OpenSearch:"
	@curl -fsS "$${OPENSEARCH_URL:-http://localhost:9200}/_cluster/health" >/dev/null \
		&& echo "OpenSearch: OK" \
		|| echo "OpenSearch: NOT READY"

.PHONY: format-check
format-check:
	@echo "Repository formatting checks will be provided by service-specific tooling."

.PHONY: git-status
git-status:
	git status --short --branch

.PHONY: clean
clean:
	@echo "Removing local generated artifacts..."
	@find . -type d \( \
		-name ".gradle" \
		-o -name "build" \
		-o -name "__pycache__" \
		-o -name ".pytest_cache" \
		-o -name "node_modules" \
		-o -name "dist" \
	\) -prune -exec rm -rf {} +
	@echo "Clean complete."