# Liverpool Challenge

Aplicación Android desarrollada en Kotlin para buscar productos del catálogo de Liverpool, mostrar resultados en lista y soportar paginación y ordenamiento por precio.

## Alcance

La app permite:

- Buscar productos por texto.
- Mostrar imagen, nombre, precio sin descuento, precio con descuento y colores disponibles.
- Cargar resultados de forma paginada.
- Ordenar por:
  - predefinido
  - menor precio
  - mayor precio

## Requisitos técnicos

- Android 9 o superior
- Kotlin 2.2.20
- Java 17
- Azul Zulu 17
- Gradle 9.4.1
- Jetpack Compose
- Paging 3
- Hilt
- Retrofit

## Arquitectura

El proyecto está organizado en capas:

- `core`
  - configuración de red
  - tema visual
- `feature/search`
  - `data`: datasource remoto y mapeo de respuestas
  - `domain`: repositorio y caso de uso
  - `ui`: pantalla, `ViewModel` y `PagingSource`

### Flujo general

1. La UI captura el texto de búsqueda y el filtro de orden.
2. El `ViewModel` expone el estado y construye el flujo de paginación.
3. `PagingSource` solicita cada página al caso de uso.
4. El datasource remoto construye la URL y consulta la API.
5. La respuesta se transforma a modelos de dominio para la UI.

## Decisiones de implementación

### Hilt

Se usa Hilt para inyectar dependencias y evitar factories manuales.
La cadena de dependencias queda así:

- `ApiService`
- `SearchRemoteDataSource`
- `SearchRepository`
- `SearchProductsUseCase`
- `SearchViewModel`

### Paging

La paginación se resolvió con `PagingSource` real por página, para que cada solicitud consulte directamente al servidor y no dependa de estado en memoria.

### Red

La URL se construye con `HttpUrl.Builder` para evitar errores de concatenación y mejorar el manejo de parámetros de búsqueda.

### UI

La pantalla está hecha con Compose y usa componentes pequeños para mantener el código legible:

- barra superior
- buscador
- menú de ordenamiento
- tarjeta de producto

Los textos visibles se manejan desde `strings.xml`.

## Estructura principal

- `app/src/main/java/com/challenge/challengeliverpool/core`
- `app/src/main/java/com/challenge/challengeliverpool/feature/search`
- `app/src/main/res/values/strings.xml`

## Cómo ejecutar

1. Abrir el proyecto en Android Studio.
2. Sincronizar Gradle.
3. Ejecutar la app en un dispositivo o emulador con Android 9 o superior.

### Entorno recomendado

- Android Studio compatible con Gradle 9.4.1 y AGP 9.2.1
- JDK 17
- Azul Zulu 17.x como distribución de Java
- Gradle Wrapper incluido en el repositorio, por lo que no hace falta instalar Gradle globalmente

## Tests

El proyecto incluye pruebas unitarias para la capa de búsqueda:

- `SearchRemoteDataSourceTest`
- `SearchRepositoryTest`
- `SearchProductsUseCaseTest`

Para ejecutarlas desde terminal:

```bash
./gradlew testDebugUnitTest
```

También se puede correr la suite completa desde Android Studio con la tarea de unit tests del módulo `app`.

## API utilizada

La app consulta la API pública de Liverpool para obtener los productos:

`https://shoppapp.liverpool.com.mx/appclienteservices/services/v3/plp`

## Notas

- La lista soporta carga incremental mediante Paging 3.
- El ordenamiento actualiza el flujo de búsqueda y recarga resultados.
- La app fue pensada para mantener el código simple, legible y fácil de extender.

## Mejoras pendientes

- Revisar la migración de `compileOptions` a la DSL moderna de AGP para reducir warnings de deprecación.
- Eliminar `ExampleUnitTest` y `ExampleInstrumentedTest` si se prefiere dejar solo pruebas propias del proyecto.
- Considerar extraer el helper de red para construir la URL en una función dedicada si se quiere aislar todavía más la lógica del endpoint.
- Revisar el estado inicial de la UI y los mensajes vacíos para que la experiencia de búsqueda sea más explícita cuando no hay resultados.
