# GamerSpawn

Frontend web de GamerSpawn desarrollado con Spring Boot y Thymeleaf. Se ejecuta
en el puerto `8080` y consume la API REST de
[gamer-spawn-backend](https://github.com/SebaleSan/gamer-spawn-backend).

## Ejecutar todo con Docker Compose (recomendado)

El repositorio del backend incluye un `docker-compose.yml` que levanta MySQL,
el backend y este frontend con un solo comando. Seguir las instrucciones de su
[README](https://github.com/SebaleSan/gamer-spawn-backend#ejecutar-todo-con-docker-compose-recomendado).

## Ejecutar localmente

Requisitos: Java 17 y el backend ejecutándose en http://localhost:8081.

```powershell
.\mvnw.cmd spring-boot:run
```

Abrir http://localhost:8080

La URL del backend se define con `backend.base-url` en
`src/main/resources/application.properties` y se puede reemplazar con la
variable de entorno `BACKEND_BASEURL`.

## Ejecutar con Docker

```powershell
docker build -t gamerspawn .
docker run -d --name gamerspawn -p 8080:8080 -e BACKEND_BASEURL=http://host.docker.internal:8081 gamerspawn
```

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin` | `admin` | Administrador |
| `user1` | `user1` | Usuario |
| `user2` | `user2` | Usuario |

El backend crea estos usuarios al iniciar. También se pueden crear cuentas
nuevas desde la página de registro.
