# Forge — local dev shortcuts (Milestone 0)
COMPOSE = docker compose -f deploy/local/docker-compose.yml

.PHONY: infra infra-down api smoke clean

infra:            ## start Postgres + Redis + local registry
	$(COMPOSE) up -d

infra-down:       ## stop local infra
	$(COMPOSE) down

api:              ## run the control-plane API (Flyway migrates on boot)
	cd services/control-plane && mvn spring-boot:run

smoke:            ## quick end-to-end check against a running API
	@curl -s localhost:8080/apps -H 'content-type: application/json' \
	  -d '{"slug":"hello","name":"Hello App","buildType":"CODE_DEPLOYED"}' >/dev/null || true
	@echo "Apps:" && curl -s localhost:8080/apps

clean: infra-down ## stop infra and remove volumes
	$(COMPOSE) down -v
