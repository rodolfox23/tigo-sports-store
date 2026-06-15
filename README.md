# Tigo Sports Store

Aplicación responsive de carrito de compras deportivas: registro/login JWT, catálogo, carrito, checkout y órdenes.

**Rama de entrega:** `APP-Rodolfo`  
**GitHub:** [https://github.com/rodolfox23/tigo-sports-store](https://github.com/rodolfox23/tigo-sports-store) (rama `APP-Rodolfo`)

## Stack


| Capa       | Tecnología                                   |
| ---------- | -------------------------------------------- |
| Backend    | Java 17, Spring Boot 3.2, Security, JWT, JPA |
| Frontend   | React 19, Vite, React Router                 |
| BD         | MySQL 8 (Docker)                             |
| Correo dev | Mailpit (SMTP local)                         |
| API docs   | Swagger, Postman (`postman/`)                |


## Arquitectura

Para efectos de la prueba se implementó como **monolito modular**, separando dominios como `auth`, `user`, `product`, `cart` y `order`. Cada módulo tiene su propio paquete (controller, service, repository, dto/entity) bajo `backend/tigo-sports-store-api/src/main/java/com/tigo/store/`.

La estructura permite evolucionar cada módulo a **microservicio independiente** sin reescribir la lógica de negocio: los límites de dominio ya están definidos y la API REST expone contratos por contexto (`/api/auth`, `/api/users`, `/api/products`, `/api/cart`, `/api/orders`).

## Estructura

```
tigo-sports-store/
├── backend/tigo-sports-store-api/
├── frontend/tigo-sports-store-web/
├── database/init.sql
├── database/migrations/
├── postman/
├── run.sh / stop.sh
└── docker-compose.yml
```

## Inicio rápido

**Requisitos:** Java 17+, Node 18+, Docker, Git.

```bash
chmod +x run.sh stop.sh
cp .env.example .env   # opcional: run.sh crea .env y JWT_SECRET si falta
./run.sh
```


| Servicio | URL                                                                                        |
| -------- | ------------------------------------------------------------------------------------------ |
| App      | [http://localhost:5173](http://localhost:5173)                                             |
| API      | [http://localhost:8080](http://localhost:8080)                                             |
| Swagger  | [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) |
| Mailpit  | [http://localhost:8025](http://localhost:8025)                                             |


- Detener app: `Ctrl+C` en `./run.sh`
- Detener Docker: `./stop.sh`
- Logs: `.run/backend.log`, `.run/frontend.log`

### Variables (.env)


| Variable                  | Default                 | Notas                                           |
| ------------------------- | ----------------------- | ----------------------------------------------- |
| `JWT_SECRET`              | —                       | Obligatorio (Base64). `openssl rand -base64 64` |
| `DB_*`                    | ver `.env.example`      | MySQL en Docker                                 |
| `VITE_API_URL`            | `http://localhost:8080` | Frontend                                        |
| `MAIL_HOST` / `MAIL_PORT` | `localhost` / `1025`    | Mailpit                                         |


## Cumplimiento del caso práctico


| #   | Requisito                                    | Estado                                  |
| --- | -------------------------------------------- | --------------------------------------- |
| 1   | Registro (validaciones 18+, email, password) | ✅                                       |
| 2   | Login JWT                                    | ✅                                       |
| 3   | Perfil consultar/actualizar                  | ✅                                       |
| 4   | Recuperación password (token real + email)   | ✅                                       |
| 5   | Búsqueda productos                           | ✅                                       |
| 6   | Catálogo fijo (imagen, precio, stock)        | ✅                                       |
| 7   | Carrito por usuario                          | ✅                                       |
| 8   | Checkout + nº orden                          | ✅                                       |
| 9   | Historial y detalle de órdenes               | ✅                                       |
| 10  | React responsive                             | ✅                                       |
| 11  | Spring Boot + CRUD por dominio               | ✅ Monolito modular: dominios `auth`, `user`, `product`, `cart`, `order` (ver sección **Arquitectura** arriba) |
| 12  | MySQL                                        | ✅                                       |
| 13  | JWT                                          | ✅                                       |


## Endpoints API

Base: `http://localhost:8080`


| Método                 | Ruta                                     | Auth |
| ---------------------- | ---------------------------------------- | ---- |
| POST                   | `/api/auth/register`                     | No   |
| POST                   | `/api/auth/login`                        | No   |
| POST                   | `/api/auth/forgot-password`              | No   |
| POST                   | `/api/auth/reset-password`               | No   |
| GET, PUT               | `/api/users/me`                          | Sí   |
| GET                    | `/api/products`, `/api/products?search=` | No   |
| GET                    | `/api/products/{id}`                     | No   |
| GET, POST, PUT, DELETE | `/api/cart`, `/api/cart/items`           | Sí   |
| POST                   | `/api/orders/checkout`                   | Sí   |
| GET                    | `/api/orders`, `/api/orders/{id}`        | Sí   |


### JWT en Swagger / Postman

1. `POST /api/auth/login` (o register)
2. Copiar `token`
3. **Authorize** → `Bearer <token>`

Postman: importar `postman/Tigo-Sports-Store.postman_collection.json` → **Auth → Login** (guarda token automático).

### Usuario de ejemplo (registro)

```json
{
  "firstName": "Juan",
  "lastName": "Perez",
  "shippingAddress": "123 Main Street",
  "email": "juan.perez@example.com",
  "birthDate": "1990-05-15",
  "password": "Password1"
}
```

## Flujo de demo sugerido

1. Registro → login
2. Buscar producto → agregar al carrito
3. Modificar cantidad / eliminar ítem
4. Checkout (editar dirección) → confirmar → ver nº orden
5. Historial de órdenes
6. (Opcional) Recuperar password → ver correo en Mailpit → reset

## Decisiones técnicas (resumen)

- **Arquitectura:** monolito modular (`auth`, `user`, `product`, `cart`, `order`) — detalle en la sección **Arquitectura** (inicio del README)
- **JWT:** HS256, stateless, expiración configurable; filtro valida cada request
- **Password:** BCrypt; reset con token SHA-256 en BD + SMTP (Mailpit)
- **Checkout:** transaccional, valida stock, genera `ORD-yyyyMMdd-XXXXXX`, vacía carrito
- **BD:** schema en `init.sql`; migraciones en `database/migrations/` para BD existentes

## Tests

```bash
cd backend/tigo-sports-store-api && ./gradlew test
cd frontend/tigo-sports-store-web && npm test
```

## Manual (sin run.sh)

```bash
docker compose up -d
export $(grep -v '^#' .env | xargs)
cd backend/tigo-sports-store-api && ./gradlew bootRun
cd frontend/tigo-sports-store-web && npm install && npm run dev
```

