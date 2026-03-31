# syntax=docker/dockerfile:1

#
# Build stage
FROM maven:3.8.5-openjdk-17-slim AS build
# Install Future certificate used by internal services
COPY deploy/CA_FUTURE.crt $JAVA_HOME/lib/security
RUN cd $JAVA_HOME/lib/security \
    && keytool -keystore cacerts -storepass changeit -noprompt -trustcacerts -importcert -alias futurecert -file CA_FUTURE.crt
RUN mkdir -p //.m2
COPY deploy/mvn_settings.xml /root/.m2/settings.xml
# using dockerignore to avoid copying unnecessary files
COPY . .
# avoiding error while npm dependencies were installed
ENV BROWSERSLIST_IGNORE_OLD_DATA=true
ARG AZURE_ARTIFACTS_PAT
ENV AZURE_ARTIFACTS_PAT=$AZURE_ARTIFACTS_PAT
RUN --mount=type=cache,target=/root/.m2/repository --mount=type=cache,target=./intranet-frontend/node --mount=type=cache,target=./intranet-frontend/node_modules mvn clean package -DskipTests
# adding label to the image to allow identify it and not removing when cleaning
LABEL origin=intranet-front-build
LABEL build=true

#
# Export stage
# Files copied here will be exported to the host into folder selected by -o option into docker.build context
#
FROM scratch AS export
COPY --from=build intranet-backend/target/intranetv3.war /artifacts/
COPY --from=build intranet-backend/target /target

#
# Package stage
#
FROM eclipse-temurin:17.0.11_9-jre-alpine
# declare variables with default values (build-args will replace it)
ARG ARG_GIT_COMMIT=0
ARG ARG_GIT_BRANCH=master
# adding labels to identify version ##
LABEL branch=$ARG_GIT_BRANCH
LABEL commit=$ARG_GIT_COMMIT
# non root user
ARG user=future
ARG group=future
ARG uid=1000
ARG gid=1000
RUN addgroup -g ${gid} ${group} && adduser -u ${uid} -G ${group} -D ${user}
RUN mkdir /Ofertas
RUN chown -R ${group}:${user} /Ofertas
# Este paquete es el que permite modificar la zona horaria con la variable de entorno TZ
RUN apk add --no-cache tzdata libgcc
ENV TZ=Europe/Madrid

WORKDIR /app
# adding logs folder
RUN mkdir logs
COPY --from=build intranet-backend/target/intranetv3.war .
#TODO intentar copiar los ficheros properties con una unica expresion
COPY --from=build intranet-backend/src/main/resources/config/application-local.properties .
COPY --from=build intranet-backend/src/main/resources/config/application-dev.properties .
COPY --from=build intranet-backend/src/main/resources/config/application-pre.properties .
COPY --from=build intranet-backend/src/main/resources/config/application-pro.properties .
EXPOSE 8080
# Change to non-root privilege
RUN chown -R ${group}:${user} .
USER future
# java -jar crawler-front.war -Dname=crawlerFront --spring.profiles.active=docker
ENTRYPOINT ["java","-jar","intranetv3.war", "-Dname=intranetv3", "--spring.profiles.active=${SPRING_PROFILE}", "--host=0.0.0.0"]

# docker build -o out --target export .
# docker build -t intranet-v3 .
# docker build --build-arg ARG_GIT_COMMIT=local-no-comit --build-arg ARG_GIT_BRANCH=local-dev --build-arg AZURE_ARTIFACTS_PAT=token -t intranet-v3 .
#docker-compose --env-file ./dev/.env -p intranetv3 up -d
