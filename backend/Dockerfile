# Imagem da API para o deploy (docs/deploy.md).
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
# O mvnw pode vir do Windows com CRLF, o que quebra o script no Linux.
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
RUN ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 servify && mkdir uploads && chown servify uploads
COPY --from=build /app/target/*.jar app.jar
USER servify
EXPOSE 8080
# O plano gratuito do Render tem 512 MB de memória.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java", "-jar", "app.jar"]
