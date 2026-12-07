# Imagem do servidor do Missão Marte, em duas etapas (ver DEPLOY.md).
#
#   docker build -t missao-marte-servidor .
#   docker run -p 8080:8080 -v missao-marte-dados:/dados missao-marte-servidor

# ---------- Etapa 1: compilar ----------
# JDK completo só aqui; ele não vai para a imagem final.
FROM eclipse-temurin:17-jdk AS compilacao
WORKDIR /fonte

# Primeiro o wrapper e o build.gradle: enquanto eles não mudam, o Docker reaproveita o
# download do Gradle e das dependências e só recompila o código.
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
# No Windows o gradlew pode vir com fim de linha CRLF, que o Linux não executa.
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null

COPY src ./src
# Os testes rodam fora do contêiner (gradlew test); aqui só o JAR.
RUN ./gradlew --no-daemon bootJar -x test

# ---------- Etapa 2: executar ----------
# Só o JRE: imagem menor e com menos ferramentas à disposição de um invasor.
FROM eclipse-temurin:17-jre
WORKDIR /app

# Usuário sem privilégios: o processo não roda como root dentro do contêiner.
RUN groupadd --system missao && useradd --system --gid missao --home /app missao \
    && mkdir /dados && chown missao:missao /dados

COPY --from=compilacao /fonte/build/libs/missao-marte-servidor.jar app.jar

# No contêiner o servidor precisa escutar em todas as interfaces (o Docker encaminha a porta).
# O banco H2 fica em /dados, que deve ser um volume para não sumir quando o contêiner for recriado.
ENV MISSAOMARTE_ENDERECO=0.0.0.0 \
    MISSAOMARTE_DADOS=/dados
VOLUME /dados
EXPOSE 8080

USER missao
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
