# Docker implementation placeholder: infra/docker/forecasting.Dockerfile
FROM python:3.12-slim AS runtime

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1

WORKDIR /app

RUN groupadd --system appgroup \
    && useradd --system \
       --gid appgroup \
       --uid 10001 \
       appuser

COPY services/forecasting/requirements.txt /app/requirements.txt

RUN pip install --no-cache-dir -r /app/requirements.txt

COPY services/forecasting/src /app/src

RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8090

CMD ["python", "-m", "src.main"]