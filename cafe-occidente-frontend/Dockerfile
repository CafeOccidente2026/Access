# Etapa de build: misma version de Node que el CI
FROM node:22.22.3-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# Etapa de ejecucion: Caddy sirve la web, manda /api al backend y hace el HTTPS (deploy/Caddyfile)
FROM caddy:2-alpine
# M2 (revision de produccion, 2-dic): parches de Alpine que la imagen de Caddy aun no trae (OpenSSL 3.5.9-r0 -> r2).
# El CVE de golang.org/x/net va dentro del binario de Caddy: se corrige cuando salga una version nueva de Caddy.
RUN apk upgrade --no-cache
COPY --from=build /app/dist/cafe-occidente-frontend/browser /srv
