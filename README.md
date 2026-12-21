# UCHoteles

Práctica 3 de Procesos de la Ingeniería del Software (4º Grado en Ingeniería Informática, Universidad de Cantabria), curso 2026-27.

Aplicación multicapa Jakarta EE para gestionar reservas de hoteles, desplegada en GlassFish 7.1.1 y construida con Maven.

## Módulos (según la especificación)

La aplicación se despliega en un único `UCHoteles.ear` que contiene:

| Módulo | Artefacto | Contenido |
|---|---|---|
| UCHotelesCommon | `UCHotelesCommon.jar` | Clases e interfaces comunes al resto de módulos |
| UCHotelesDAO | `UCHotelesDAO.jar` | Componentes de la capa DAO (persistencia con JPA y MySQL, práctica 3.3) |
| UCHotelesBusiness | `UCHotelesBusiness.jar` | Componentes de la capa de negocio |
| UCHotelesIntegracion | — (no se empaqueta) | Pruebas de integración negocio + DAO con el contenedor embebido |
| UCHotelesWeb | `UCHotelesWeb.war` | Componentes de la capa de presentación web (práctica 3.4) |
| UCHotelesEAR | `UCHoteles.ear` | Empaquetado de la aplicación completa |
| UCHotelesAceptacion | — (no se empaqueta) | Pruebas de aceptación de Reservar y de seguridad con Selenium |

## Documentación

- `docs/`: informe de la práctica (3.1: arquitectura, diseño detallado y plan de pruebas; 3.2: implementación de la capa de negocio; 3.3: capa de persistencia; 3.4: capa web; 3.5: seguridad) y material de análisis.

## Compilar y desplegar

- Requisitos (práctica 3.3): MySQL 8.0.30 con las bases de datos `uchoteles` y `uchoteles_test`, y en GlassFish el pool `UCHotelesPool` y el recurso `jdbc/uchoteles` (ver `docs/3.3-persistencia.md`).
- `mvn clean install` compila los módulos, pasa las pruebas unitarias y las de integración y genera `UCHotelesEAR/target/UCHoteles.ear`. Las de integración necesitan la variable `GLASSFISH_HOME` y el dominio de GlassFish parado; para saltarlas: `mvn clean install -DskipITs`.
- `asadmin deploy --force=true UCHotelesEAR/target/UCHoteles.ear` lo despliega en GlassFish. La web queda en `http://localhost:8081/UCHoteles/`.
- `mvn verify -pl UCHotelesAceptacion -DskipAceptacion=false` pasa las pruebas de Selenium sobre la aplicación desplegada (con GlassFish y MySQL arrancados). Borra los datos de `uchoteles` y carga los de prueba (ver `docs/3.4-web.md`). Las de seguridad necesitan además los usuarios `gerente1` y `cliente1` en GlassFish (ver `docs/3.5-seguridad.md`).

## Flujo de trabajo con Git

- `main`: rama estable. Solo recibe trabajo terminado, integrado mediante Pull Request en GitHub.
- Una rama por subpráctica, creada desde `main`:
  - `p3.1-diseno`
  - `p3.2-negocio`
  - `p3.3-dao`
  - `p3.4-web`
  - `p3.5-seguridad`
- Al terminar una subpráctica: push de la rama, Pull Request `p3.x-… → main` en GitHub, *Merge*, y después `git checkout main` y `git pull`.
- Integración continua (GitHub Actions, desde la 3.2): fichero `.github/workflows/build.yml` basado en el del seminario. Se lanza en cada `push` a cualquier rama y en cada `pull_request` a `main`, y ejecuta `mvn -B clean package` (pruebas unitarias, con un contenedor `mysql:8.0.30` para la de la capa DAO).
