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
