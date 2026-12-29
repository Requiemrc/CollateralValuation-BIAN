# Consulta de Valuación de Garantías

App móvil que consulta cuánto vale un activo entregado como garantía de un préstamo, por ejemplo un inmueble. Usa una API serverless en AWS con rutas basadas en **BIAN**, un estándar de arquitectura para la banca.

Proyecto académico individual del curso Arquitectura Empresarial, Universidad Ricardo Palma (2026-2). Todos los datos son ficticios.

<p>
  <img src="docs/screenshots/valuation-success.png" width="250" alt="Valuación encontrada">
  <img src="docs/screenshots/valuation-error.png" width="250" alt="Valuación no encontrada">
</p>

## Arquitectura

![Arquitectura: la app Android consulta API Gateway, Lambda y DynamoDB](docs/architecture.drawio.svg)

## Tecnologías

| Parte | Tecnología |
|---|---|
| App | Kotlin, Jetpack Compose, Ktor Client |
| Contrato de la API | OpenAPI 3.0.3, SwaggerHub |
| Backend | Amazon API Gateway, AWS Lambda |
| Base de datos | Amazon DynamoDB |
| Seguridad | Rol IAM con mínimo privilegio |

## API

```http
GET /CollateralAssetAdministration/{collateralassetadministrationid}/Valuation/{valuationid}/Retrieve
```

| Segmento | Significado en BIAN |
|---|---|
| `CollateralAssetAdministration` | Service Domain: administra los activos en garantía |
| `{collateralassetadministrationid}` | ID del Control Record, por ejemplo `CAA-0001` |
| `Valuation` | Behavior Qualifier: la valuación del activo |
| `{valuationid}` | ID de la valuación, por ejemplo `VAL-0001` |
| `Retrieve` | Action Term: consultar |

| Respuesta | Cuándo ocurre |
|---|---|
| `200` | La valuación existe |
| `404` | La valuación no existe |

## Decisiones de diseño

- **Contrato primero:** la API se definió en OpenAPI y luego se importó en API Gateway.
- **Mínimo privilegio:** la función Lambda solo tiene los permisos que necesita.
- **Errores claros:** la app informa al usuario cuando no encuentra una valuación.

## Pruebas realizadas

Se probaron registros existentes e inexistentes en SwaggerHub, la consola de AWS, Swagger Explore y el emulador de Android. Se confirmaron las respuestas `200` y `404`.

## Cómo ejecutar la app

1. Clona el repositorio y ábrelo en Android Studio.
2. Configura la URL base de tu propia API.
3. Ejecuta la app en un emulador o dispositivo Android.

## Autor

Francisco Requena · [franciscorequena.dev](https://franciscorequena.dev) · [LinkedIn](https://www.linkedin.com/in/franrequena)
