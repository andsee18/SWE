FROM maven:3.9.11-eclipse-temurin-21@sha256:6fdc855a6ed81d288ca7ca37ac6ff5e9308b612485c0801d70b25a858c83d237 AS backend-base
WORKDIR /workspace
COPY bookexchange_backend/pom.xml bookexchange_backend/pom.xml
RUN mvn --batch-mode -f bookexchange_backend/pom.xml dependency:go-offline
COPY bookexchange_backend/src bookexchange_backend/src

FROM backend-base AS backend-package
RUN mvn --batch-mode -f bookexchange_backend/pom.xml package -DskipTests

FROM node:20.20.2-bookworm-slim@sha256:2cf067cfed83d5ea958367df9f966191a942351a2df77d6f0193e162b5febfc0 AS frontend-build
WORKDIR /workspace/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM backend-base AS tests
COPY --from=frontend-build /usr/local /usr/local
COPY --from=frontend-build /workspace/frontend /workspace/frontend
ENV CI=true
CMD ["sh", "-c", "mvn --batch-mode -f bookexchange_backend/pom.xml test && npm --prefix frontend test -- --watchAll=false"]

FROM eclipse-temurin:21-jre-jammy@sha256:a1f290685211bdddc1bae17d9de360807e6e2c21db84111d9420416786905e9c AS app
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        nginx=1.18.0-6ubuntu14.24 \
        supervisor=4.2.1-1ubuntu1 \
        curl=7.81.0-1ubuntu1.30 \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=backend-package /workspace/bookexchange_backend/target/backendjava-0.0.1-SNAPSHOT.jar /app/app.jar
COPY --from=frontend-build /workspace/frontend/build /usr/share/nginx/html
COPY docker/nginx-release.conf /etc/nginx/sites-available/default
COPY docker/supervisord.conf /etc/supervisor/conf.d/bookexchange.conf
RUN mkdir -p /data
EXPOSE 80 5000
CMD ["/usr/bin/supervisord", "-n", "-c", "/etc/supervisor/supervisord.conf"]
