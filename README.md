# UCHoteles

Práctica 3 de Procesos de la Ingeniería del Software (4º Grado en Ingeniería Informática, Universidad de Cantabria), curso 2026-27.

Aplicación multicapa Jakarta EE para gestionar reservas de hoteles, desplegada en GlassFish 7.1.1 y construida con Maven.

## Módulos previstos (según la especificación)

La aplicación se despliega en un único `UCHoteles.ear` que contiene:

| Módulo | Artefacto | Contenido |
|---|---|---|
| UCHotelesCommon | `UCHotelesCommon.jar` | Clases e interfaces comunes al resto de módulos |
| UCHotelesDAO | `UCHotelesDAO.jar` | Componentes de la capa DAO (persistencia) |
| UCHotelesBusiness | `UCHotelesBusiness.jar` | Componentes de la capa de negocio |
| UCHotelesWeb | `UCHotelesWeb.war` | Componentes de la capa de presentación web |
| UCHotelesEAR | `UCHoteles.ear` | Empaquetado de la aplicación completa |

## Documentación

- `docs/`: informe de la práctica 3.1 (arquitectura, diseño detallado y plan de pruebas) y material de análisis.

## Flujo de trabajo con Git

- `main`: rama estable. Solo recibe trabajo terminado, integrado mediante Pull Request en GitHub.
- Una rama por subpráctica, creada desde `main`:
  - `p3.1-diseno`
  - `p3.2-negocio`
  - `p3.3-dao`
  - `p3.4-web`
  - `p3.5-seguridad`
- Al terminar una subpráctica: push de la rama, Pull Request `p3.x-… → main` en GitHub, *Merge*, y después `git checkout main` y `git pull`.
- Integración continua (GitHub Actions, a partir de la 3.2, cuando exista el `pom.xml` raíz): fichero `.github/workflows/build.yml` basado en el del seminario. Se lanza en cada `push` a cualquier rama y en cada `pull_request` a `main`.
