FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q dependency:go-offline || true
COPY src ./src
RUN mvn -q clean package -DskipTests

FROM tomcat:9.0-jdk8-temurin
LABEL org.opencontainers.image.source="https://github.com/kokunas/fraud-cve"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /build/target/fraud-cve.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
