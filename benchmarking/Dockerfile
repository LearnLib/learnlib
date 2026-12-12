FROM maven:3.9.16-eclipse-temurin-25-alpine AS builder

RUN apk add git

WORKDIR /build
RUN git clone --depth 1 --branch develop https://github.com/LearnLib/automatalib.git automatalib-git
WORKDIR /build/automatalib-git
RUN mvn -B install -DskipTests

WORKDIR /build
ADD . .
RUN mvn -B package -DskipTests -Pjlink,!examples,!cli

##########################

FROM alpine:3.23.5

EXPOSE 8080
VOLUME ["/app/data", "/app/systems"]

WORKDIR /app
COPY --from=builder /build/benchmarking/target/maven-jlink/default .
COPY benchmarking/systems systems
RUN mkdir -p data

CMD ./bin/app

## build (from the project root) via
# docker build -f benchmarking/Dockerfile -t learnlib-benchmarking .

## save via
# docker image save <IMG:TAG> | gzip > learnlib-benchmarking.tar.gz

## load via
# docker image load < learnlib-benchmarking.tar.gz

## run (initially) via
# docker run -p 8080:8080 --name learnlib-benchmarking [-v /path/to/storage/:/app/data] learnlib-benchmarking:latest

## manage via
# docker stop learnlib-benchmarking
# docker start learnlib-benchmarking
