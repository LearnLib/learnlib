# FROM maven:3.9.16-eclipse-temurin-25-alpine AS builder
#
# RUN apk add git
#
# WORKDIR /build
# RUN git clone --depth 1 --branch develop https://github.com/LearnLib/automatalib.git automatalib-git
# WORKDIR /build/automatalib-git
# RUN mvn -B install -DskipTests
#
# WORKDIR /build
# RUN git clone --depth 1 --branch develop https://github.com/LearnLib/learnlib.git learnlib-git
# WORKDIR /build/learnlib-git
# RUN mvn -B install -DskipTests
#
# WORKDIR /build
# # download all dependencies first to enable caching
# ADD pom.xml .
# RUN mvn -B dependency:go-offline
#
# ADD src src
# RUN mvn -B package -Pjlink
#
# ##########################
#
# FROM alpine:3.23.5
#
# WORKDIR /app
# COPY --from=builder /build/target/maven-jlink/default .
# COPY systems systems
# RUN mkdir data
#
# CMD ./bin/app

####################

FROM gcr.io/distroless/java-base-debian13

EXPOSE 8080
VOLUME ["/app/data", "/app/systems"]

WORKDIR /app
COPY target/maven-jlink/default .

COPY systems systems

ENTRYPOINT ["/app/bin/java", "-m", "de.learnlib.benchmarking/de.learnlib.benchmarking.Main"]

## build (from the project root) via
# docker build -f benchmarking/Dockerfile -t learnlib-benchmarking .
# docker build -t learnlib-benchmarking .

## save via
# docker image save <IMG:TAG> | gzip > learnlib-benchmarking.tar.gz

## load via
# docker image load < learnlib-benchmarking.tar.gz

## run (initially) via
# docker run -p 8080:8080 --name learnlib-benchmarking [-v /path/to/storage/:/app/data] learnlib-benchmarking:latest

## manage via
# docker stop learnlib-benchmarking
# docker start learnlib-benchmarking
