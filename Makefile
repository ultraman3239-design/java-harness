.PHONY: dev test verify verify-all api-gen api-check schema-gen seed fmt clean

dev:
	docker compose -f deploy/dev-compose.yaml up -d --wait
	@echo "启动应用请加 profile: SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run"

test:
	mvn -q test

verify:
	./scripts/verify.sh fast

verify-all:
	./scripts/verify.sh all

api-gen:
	./scripts/gen-api.sh

api-check:
	./scripts/check-breaking.sh

schema-gen:
	./scripts/gen-db-schema.sh

seed:
	./scripts/seed.sh

fmt:
	mvn -q spotless:apply

clean:
	mvn -q clean
