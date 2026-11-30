# pg_dump de la misma version que la base (PostgreSQL 18) y rclone para subir el respaldo a DigitalOcean Spaces.
FROM postgres:18
RUN apt-get update \
    && apt-get install -y --no-install-recommends rclone ca-certificates \
    && rm -rf /var/lib/apt/lists/*
COPY respaldo.sh restaurar.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/respaldo.sh /usr/local/bin/restaurar.sh
ENTRYPOINT ["respaldo.sh"]
