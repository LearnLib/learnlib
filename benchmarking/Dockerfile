FROM maven:3.10.2-eclipse-temurin-25-alpine AS builder

RUN apk add git

WORKDIR /build
RUN git clone --depth 1 --branch develop https://github.com/LearnLib/automatalib.git automatalib-git
WORKDIR /build/automatalib-git
RUN mvn -B install -DskipTests

WORKDIR /build
ADD . .
RUN mvn -B package -DskipTests -Pbenchmarking

##########################

FROM alpine:3.25.1

EXPOSE 8080
VOLUME ["/app/data", "/app/systems"]
ENV JAVA_TOOL_OPTIONS=" "

WORKDIR /app
COPY --from=builder /build/benchmarking/target/maven-jpackage/learnlib-benchmarking .
COPY benchmarking/systems systems
RUN mkdir -p data

ENTRYPOINT ["./bin/learnlib-benchmarking"]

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
