# 1) Build stage: Maven ile WAR üret
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# 2) Run stage: Tomcat üzerinde çalıştır
FROM tomcat:10.1-jdk21-temurin

# Render web service PORT env verir (default 10000). :contentReference[oaicite:1]{index=1}
COPY docker/start.sh /start.sh
RUN chmod +x /start.sh

# WAR'ı Tomcat'e deploy et
COPY --from=build /app/target/BatakGameBackk.war /usr/local/tomcat/webapps/BatakGameBackk.war

CMD ["/start.sh"]
