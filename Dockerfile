# syntax=docker/dockerfile:1

#
# Build stage
#
FROM maven:3.8.6-eclipse-temurin-8-focal AS build
ARG ARG_NEXUS_USERNAME
ARG ARG_NEXUS_PWD
# Using Nexus repo
ENV NEXUS_USERNAME=$ARG_NEXUS_USERNAME
ENV NEXUS_PWD=$ARG_NEXUS_PWD
# Install Future certificate - Nexus and Sonar
COPY deploy/CA_FUTURE.crt $JAVA_HOME/jre/lib/security
RUN cd $JAVA_HOME/jre/lib/security \
    && keytool -keystore cacerts -storepass changeit -noprompt -trustcacerts -importcert -alias futurecert -file CA_FUTURE.crt
RUN mkdir -p /root/.m2
COPY deploy/mvn_settings.xml /root/.m2/settings.xml

#
# Package stage
#
FROM build as package
WORKDIR /code
# using dockerignore to avoid copying unnecessary files
COPY . .
# avoiding error while npm dependencies were installed
ENV BROWSERSLIST_IGNORE_OLD_DATA=true
RUN --mount=type=cache,target=/root/.m2/repository --mount=type=cache,target=./frontend/node --mount=type=cache,target=./frontend/node_modules mvn clean package -DskipTests
# adding label to the image to allow identify it and not removing when cleaning
LABEL origin=frontend
LABEL build=true

#
# Production stage
#
FROM openjdk:8-jre-alpine as production
# declare variables with default values (build-args will replace it)
ARG ARG_GIT_COMMIT=0
ARG ARG_GIT_BRANCH=unknown
# adding labels to identify version
LABEL branch=$ARG_GIT_BRANCH
LABEL commit=$ARG_GIT_COMMIT
# non root user
ARG user=future
ARG group=future
ARG uid=1000
ARG gid=1000
RUN addgroup -g ${gid} ${group} && adduser -u ${uid} -G ${group} -D ${user}
WORKDIR /app
# adding logs folder
RUN mkdir logs
COPY --from=build backend/target/intranetv3.war .
COPY --from=build backend/src/main/resources/config/application-docker.yml .
EXPOSE 8099
# Change to non-root privilege
RUN chown -R ${group}:${user} .
USER future
# java -jar crawler-front.war -Dname=crawlerFront --spring.profiles.active=docker
ENTRYPOINT ["java","-jar","intranetv3.war", "-Dname=intranetv3", "--spring.profiles.active=docker", "--host=0.0.0.0"]

# docker build -o out --target export .
# docker build --build-arg ARG_GIT_COMMIT=${GIT_COMMIT_ID} --build-arg ARG_GIT_BRANCH=${SRC_BRANCH} --build-arg ARG_NEXUS_USERNAME --build-arg ARG_NEXUS_PWD .

FROM build as development

WORKDIR /root

# Install Git
RUN apt-get update && \
    apt-get install -y git

# Install Node
RUN curl -sL https://deb.nodesource.com/setup_14.x | bash - && \
    apt-get install -y nodejs

# Add entrypoint and grant permissions
ADD entrypoint.sh .
RUN chmod +x entrypoint.sh

# Create code folder for git repository
RUN mkdir -p ~/repository
WORKDIR /root/repository

CMD ["/root/entrypoint.sh"]
