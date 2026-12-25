# In the devcontainer the password is a mounted file, on the host varlock provides it
secret := "/run/secrets/POSTGRES_PASSWORD"
in_container := path_exists(secret)
in_api := if in_container == "true" { "cd api &&" } else { "cd api && varlock run --path ../ --" }
with_secret := if in_container == "true" { 'POSTGRES_PASSWORD="$(cat ' + secret + ')"' } else { "" }

dev:
  varlock run -- docker compose -f compose.yml -f .devcontainer/compose.yml up -d --build --wait

run:
  {{in_api}} ./mvnw spring-boot:run

test *args:
  {{in_api}} ./mvnw test {{args}}

build:
  {{in_api}} ./mvnw clean package

db:
  varlock run -- docker compose up -d --wait

secrets:
  gitleaks git --pre-commit --staged --redact
  {{with_secret}} varlock run -- varlock scan --staged

secrets-all:
  gitleaks git --redact

seal:
  varlock encrypt --file .env
