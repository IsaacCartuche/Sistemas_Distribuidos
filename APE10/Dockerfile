FROM eclipse-temurin:17-jre AS runtime

WORKDIR /app

# Copiar fuentes y compilar
COPY src/ ./src/
RUN javac src/*.java

# Crear directorio de salida para el CSV de resultados
RUN mkdir -p out

# Ejecutar la simulación del algoritmo Bully
CMD ["java", "-cp", "src", "Main"]
