# ☕ ApliCompras — Café Occidente

Sistema web de **compras de café** de la Cooperativa de Caficultores de Occidente de Nariño (Café Occidente). Reemplaza
la aplicación AplicCompras de Microsoft Access por una aplicación web con **una sola base de datos para todos los
puntos de compra**.

🌐 Producción: **https://compras.cafeoccidente.co** · 🚀 En operación desde el **14 de diciembre de 2026**

---

## 📚 Documentación

| Documento | Para quién | Markdown | Word |
|---|---|---|---|
| 📖 Guía de uso | Fieles de compra, administradores y operaciones | [guia-de-uso.md](docs/guia-de-uso.md) | `Guia_de_Uso_ApliCompras_v1.1.docx` |
| 🛠️ Manual de operación y entrega | Quien administra el servidor | [manual-de-operacion.md](docs/manual-de-operacion.md) | `Manual_de_Operacion_y_Entrega_CafeOccidente_v1.1.docx` |
| ☁️ Despliegue en DigitalOcean | Quien monta o reconstruye producción | [despliegue-digitalocean.md](docs/despliegue-digitalocean.md) | — |
| 📋 Requerimientos funcionales (v1.7) | Desarrollo y área de compras | [requerimientos-funcionales.md](docs/requerimientos-funcionales.md) | `Requerimientos_Funcionales_CafeOccidente_v1.7.docx` |
| 🔒 Requerimientos no funcionales (v1.2) | Desarrollo y auditoría | [requerimientos-no-funcionales.md](docs/requerimientos-no-funcionales.md) | `Requerimientos_No_Funcionales_CafeOccidente_v1.2.docx` |
| 👤 Historias de usuario (v1.4) | Desarrollo y pruebas | [historias-de-usuario.md](docs/historias-de-usuario.md) | `Historias_de_Usuario_CafeOccidente_v1.4.docx` |
| 🧩 Épicas (v1.2) | Planeación | [epicas.md](docs/epicas.md) | `Epicas_CafeOccidente_v1.2.docx` |
| 🗓️ Sprints y cronograma | Planeación y seguimiento | [sprints-y-cronograma.md](docs/sprints-y-cronograma.md) | `Sprints_y_Cronograma_CafeOccidente_v1.1.docx` |
| 📐 Diagramas | Desarrollo | [diagramas.md](docs/diagramas.md) · fuentes en [docs/diagramas](docs/diagramas) | `Diagramas_CafeOccidente_v1.1.docx` |

Responsable: **Daniers Alexander Solarte Limas**. Revisión y aprobación: **Juan Manuel** (revisión visual, sin firma).

---

## 🏗️ Arquitectura

![Despliegue](docs/diagramas/despliegue.png)

| Capa | Tecnología |
|---|---|
| 🖥️ Frontend | Angular 22 + Tailwind CSS v4 (componentes standalone, OnPush, signals) |
| ⚙️ Backend | Spring Boot 4 · Java 21 · Spring Security + JWT · monolito modular por dominio |
| 🗄️ Base de datos | PostgreSQL 18 · migraciones con Flyway (`ddl-auto: validate`) |
| ☁️ Producción | DigitalOcean: Droplet con Docker (Caddy, backend, respaldo) + PostgreSQL administrado + Spaces |
| ✅ Calidad | GitHub Actions (pruebas) + SonarCloud (cobertura ≥ 80 %, duplicación ≤ 3 %) |

```
Migracion de Access/
├── cafe-occidente-frontend/   Angular (core/, shared/ui/, features/, public/assets/data/)
├── cafeoccidente-backend/     Spring Boot (common, users, controlrecord, purchases, inventory, supplies, history, accounting)
├── deploy/digitalocean/       docker-compose de producción, respaldo y restauración
├── scripts/                   carga de los datos de Access (carga_definitiva.py y apoyo)
└── docs/                      documentación y diagramas
```

---

## 💻 Correr en local

**Requisitos:** Git, Node.js 22.22.3+ con npm 10+, Docker Desktop. JDK 21 solo para abrir el backend en un IDE.

```bash
# Backend + base de datos (http://localhost:8090)
cd cafeoccidente-backend
cp .env.example .env          # ajustar valores locales; el .env nunca se sube
docker compose up --build

# Frontend (http://localhost:4200)
cd cafe-occidente-frontend
npm install
npm start
```

El primer arranque crea el usuario administrador con `ADMIN_USERNAME` y `ADMIN_PASSWORD` del `.env`.
Pruebas: `npm test` (frontend) y `./mvnw verify` (backend).

---

## 🔀 Cómo se trabaja

1. Rama nueva desde `develop` por cada historia o corrección.
2. Pull Request a `develop` con **CI y SonarCloud en verde**.
3. Bloques terminados pasan de `develop` a `main` por Pull Request.
4. `main` se despliega con el script de actualización (respaldo primero). Ver el [manual de operación](docs/manual-de-operacion.md).

**Convenciones:** código en inglés y comentarios en español · cero textos y colores fijos en el frontend (JSON y
tokens de `styles.css`) · todo cambio de la base es una migración nueva de Flyway · nunca se suben `.env`, claves
ni datos reales.

---

## 🔐 Seguridad

- Las claves viven solo en el servidor (`.env.prod`) y en el gestor de contraseñas de la empresa.
- Producción: SSH solo con llave y desde IP autorizadas; la base solo acepta al servidor y con SSL verificado.
- Respaldo diario a las 23:00 (30 días) en otra región.
- ¿Encontró un problema de seguridad? Avise al administrador del sistema; no lo publique en un issue.

---

© 2026 Cooperativa de Caficultores de Occidente de Nariño — Café Occidente. Uso interno.
