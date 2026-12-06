# Como o Render monta e roda o GameHub.

# Etapa 1: compila o projeto com o Maven Wrapper.
# Os testes não rodam aqui porque precisam de um Postgres; rode-os no computador com ./mvnw test.
FROM eclipse-temurin:21-jdk AS compilacao
WORKDIR /app
COPY . .
RUN chmod +x mvnw && ./mvnw -q -DskipTests package

# Etapa 2: imagem final só com o Java e o .jar gerado.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=compilacao /app/target/gamehub-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# O plano grátis tem pouca CPU: estas opções deixam o Java mais leve ao ligar.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-jar", "app.jar"]
