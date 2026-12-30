FROM python:3.11-slim

WORKDIR /app

# Instalar dependencias Python
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Copiar todo el código de la APE 4 (está bajo la subcarpeta ape/)
COPY ape/ ./ape/

# PYTHONPATH para que app.py encuentre productor, procesador, gateway y cliente
ENV PYTHONPATH=/app/ape

# Puertos: workers TCP 7001/7002, gateway API externa 6000 (opcional)
EXPOSE 7001 7002 6000

# Ejecutar el orquestador principal desde la subcarpeta ape/
CMD ["python", "ape/cliente_system/app.py"]
