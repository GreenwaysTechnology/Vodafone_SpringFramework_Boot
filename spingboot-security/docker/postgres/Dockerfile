# PostgreSQL image for the Employee / JWT security application
FROM postgres:17-alpine

# Defaults - override at runtime with -e or in docker-compose.yml
ENV POSTGRES_DB=employeedb \
    POSTGRES_USER=empuser \
    POSTGRES_PASSWORD=emppass \
    TZ=Asia/Kolkata

# Scripts in this folder run once, when the data volume is first initialised
COPY init.sql /docker-entrypoint-initdb.d/01-init.sql

EXPOSE 5432

HEALTHCHECK --interval=10s --timeout=5s --retries=5 \
  CMD pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB" || exit 1
