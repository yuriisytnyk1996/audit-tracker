run:
  cd api && ./mvnw spring-boot:run

test:
  cd api && ./mvnw test

build:
  cd api && ./mvnw clean package

secrets:
  gitleaks git --pre-commit --staged --redact

secrets-all:
  gitleaks git --redact
