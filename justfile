in_api := "cd api && varlock run --path ../ --"

dev:
  varlock run -- docker compose -f compose.yml -f .devcontainer/compose.yml up -d

run:
  {{in_api}} ./mvnw spring-boot:run

test:
  {{in_api}} ./mvnw test

build:
  {{in_api}} ./mvnw clean package

db:
  varlock run -- docker compose up -d

secrets:
  gitleaks git --pre-commit --staged --redact

secrets-all:
  gitleaks git --redact

[macos]
seal:
  varlock keychain import .env

[linux]
seal:
  varlock encrypt --file .env
