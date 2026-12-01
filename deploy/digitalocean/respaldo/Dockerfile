# pg_dump de la misma version que la base (PostgreSQL 18) y rclone para subir el respaldo a DigitalOcean Spaces.
FROM postgres:18
# M3 (revision de produccion, 2-dic): los parches de seguridad de Debian que la imagen base aun no trae.
RUN apt-get update \
    && apt-get upgrade -y \
    && apt-get install -y --no-install-recommends rclone ca-certificates \
    && rm -rf /var/lib/apt/lists/* \
    # gosu solo lo usa el arranque del servidor PostgreSQL, que aqui no corre (ENTRYPOINT respaldo.sh); trae CVE de Go.
    && rm -f /usr/local/bin/gosu
COPY respaldo.sh restaurar.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/respaldo.sh /usr/local/bin/restaurar.sh
ENTRYPOINT ["respaldo.sh"]
