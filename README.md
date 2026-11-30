# Cookly — Explorador de recetas

**Cookly** es una aplicación Android para explorar platos por categoría, buscar recetas por nombre o por ingrediente, ver cómo prepararlas paso a paso y guardarlas en una **libreta de cocina personal** que funciona sin internet.
Consume la API pública de **[TheMealDB](https://www.themealdb.com/api.php)** y está desarrollada en **Kotlin** con arquitectura **MVVM**.

> **Video demostrativo:** [Ver acá](https://drive.google.com/file/d/1oXTMkZaSfCPOuSwZx-H7okr2lK8RnQqC/view?usp=sharing)

---

## Capturas

<p align="center">
  <img src="docs/screenshots/welcome.png" width="200" alt="Pantalla de bienvenida" />
  &nbsp;
  <img src="docs/screenshots/list.png" width="200" alt="Listado por categoría" />
  &nbsp;
  <img src="docs/screenshots/search.png" width="200" alt="Búsqueda por nombre" />
</p>
<p align="center">
  <img src="docs/screenshots/detail.png" width="200" alt="Detalle en Jetpack Compose" />
  &nbsp;
  <img src="docs/screenshots/notebook.png" width="200" alt="Mi libreta de cocina" />
  &nbsp;
  <img src="docs/screenshots/offline.png" width="200" alt="Detalle sin conexión" />
</p>

### Modo oscuro

<p align="center">
  <img src="docs/screenshots/dark/welcome.png" width="200" alt="Pantalla de bienvenida en modo oscuro" />
  &nbsp;
  <img src="docs/screenshots/dark/list.png" width="200" alt="Listado por categoría en modo oscuro" />
  &nbsp;
  <img src="docs/screenshots/dark/search.png" width="200" alt="Búsqueda por nombre en modo oscuro" />
</p>
<p align="center">
  <img src="docs/screenshots/dark/detail.png" width="200" alt="Detalle en modo oscuro" />
  &nbsp;
  <img src="docs/screenshots/dark/notebook.png" width="200" alt="Mi libreta en modo oscuro" />
  &nbsp;
  <img src="docs/screenshots/dark/offline.png" width="200" alt="Detalle sin conexión en modo oscuro" />
</p>

---

## Funcionalidades

- **Listado por categoría** (Fragment + XML + RecyclerView en grilla): chips con las 14 categorías de la API; cada receta muestra su miniatura (Picasso) y su nombre.
- **Buscador en tiempo real** por **nombre del plato** o por **ingrediente principal**, con *debounce* de 500 ms para no llamar a la API en cada letra. Al borrar el texto vuelve a la categoría elegida.
- **Detalle en Jetpack Compose:** foto en alta calidad, categoría, área de origen, ingredientes con sus medidas e instrucciones numeradas paso a paso. Botón para ver el video en YouTube si la receta lo tiene.
- **Libreta de cocina (SQLite):** guardar y quitar recetas desde el detalle; pestaña **"Mi libreta"** con las recetas guardadas, disponible **sin conexión**.
- **Detalle offline:** si no hay internet y la receta está guardada, se muestra la copia local con un aviso.
- **Manejo de errores:** sin conexión, tiempo de espera agotado, errores HTTP, JSON inválido, receta inexistente, errores de base de datos y apps externas inexistentes. Las búsquedas sin resultados se distinguen de los errores (sin botón "Reintentar").
- **Soporta la rotación** sin perder datos ni repetir peticiones (grilla de 2 columnas en vertical y 4 en horizontal).
- **Identidad propia:** logo e ícono adaptativo, pantalla de apertura (splash del sistema + bienvenida animada en Compose), paleta "océano y lima" y tipografías **Fraunces** (títulos) y **DM Sans** (texto), compartidas entre las pantallas XML y Compose.
- **Modo claro / oscuro:** sigue el tema del teléfono o se elige con el botón luna / sol junto al buscador. La elección se guarda (SharedPreferences) y la apertura de la app también sale en el tema elegido.

---

## Requisitos de la consigna

| # | Requisito | Dónde se cumple |
|---|---|---|
| 1 | Arquitectura **MVVM** | Un ViewModel por pantalla (`MealListViewModel`, `DetailViewModel`, `NotebookViewModel`) que expone `LiveData<UiState>`; las vistas solo observan y dibujan |
| 2 | **Retrofit + Gson** | `data/remote/MealApi.kt`, `RetrofitClient.kt` y `MealDtoDeserializer.kt` |
| 3 | **RecyclerView** con Adapter y ViewHolder en XML | `ui/list/MealAdapter.kt` (`ListAdapter` + `DiffUtil`), reutilizado en la lista principal y en la libreta |
| 4 | Persistencia con **SQLite** | `data/local/CooklyDbHelper.kt` y `NotebookDao.kt` |
| 5 | Al menos un **Fragment** | `MealListFragment` y `NotebookFragment`, dentro de `MainActivity` con navegación inferior |
| 6 | **Jetpack Compose** | Pantalla de detalle (`ui/detail/DetailScreen.kt`, `DetailComponents.kt`) y bienvenida animada (`ui/welcome/WelcomeScreen.kt`) |
| 7 | **Picasso** | Miniaturas de la grilla (`MealAdapter`) y foto del detalle (`MealImage`, mediante `AndroidView`) |

---

## Arquitectura

```
API (JSON) ─Retrofit + Gson─▶ DTO ─Mapper─▶ Modelo ─▶ Repository ─▶ ViewModel ─LiveData<UiState>─▶ View
                                                        ▲
                                     SQLite (libreta) ──┘
```

- **View:** solo dibuja el estado y avisa las acciones del usuario. Fragments con XML para las listas; Jetpack Compose para el detalle.
- **ViewModel:** guarda el estado de la pantalla (sobrevive a la rotación) y decide qué pedir.
- **Repository:** única puerta de entrada a los datos. `MealRepository` (API) y `NotebookRepository` (SQLite). Todas las llamadas pasan por `safeCall`, que las ejecuta en `Dispatchers.IO` y devuelve un `Result`.
- **UiState:** clase sellada con `Loading`, `Success`, `Empty` y `Error`.

```
com.example.coockly
├── data/
│   ├── remote/       MealApi, RetrofitClient, MealDtoDeserializer, dto/
│   ├── mapper/       MealMapper (DTO → modelo)
│   ├── model/        Meal, MealSummary, Ingredient, Category
│   ├── local/        CooklyDbHelper, NotebookDao
│   └── repository/   MealRepository, NotebookRepository
├── ui/
│   ├── welcome/      WelcomeActivity, WelcomeScreen (apertura de la app)
│   ├── main/         MainActivity (encabezado, pestañas y navegación inferior)
│   ├── list/         MealListFragment, MealListViewModel, MealAdapter, SearchType
│   ├── detail/       DetailActivity, DetailViewModel, DetailScreen, DetailComponents
│   ├── notebook/     NotebookFragment, NotebookViewModel
│   └── theme/        CooklyTheme, Type (colores y fuentes de Compose)
└── util/             UiState, SafeCall, ErrorMapper, ViewModelFactory
```

---

## Patrones de diseño

| Patrón | Dónde |
|---|---|
| **MVVM** | Toda la app |
| **Repository** | `MealRepository`, `NotebookRepository` |
| **Singleton** | `RetrofitClient` (`object`), `CooklyDbHelper` (`getInstance`) |
| **Factory** | `ViewModelFactory`: crea los ViewModels que necesitan repositorios |
| **Adapter** | `MealAdapter` (lista → celdas) y `MealDtoDeserializer` (40 campos sueltos → lista de ingredientes) |
| **DAO** | `NotebookDao`: único lugar con SQL |
| **Observer** | Las vistas observan `LiveData` |
| **Inyección de dependencias manual** | Los repositorios y ViewModels reciben sus dependencias por constructor |

---

## Decisiones técnicas

- **La API devuelve `{"meals": null}`** (no una lista vacía) cuando no hay resultados: el DTO es nullable y el Repository lo convierte en lista vacía.
- **Ingredientes:** la API los manda como 40 campos sueltos (`strIngredient1…20`, `strMeasure1…20`). Un `JsonDeserializer` de Gson los junta en una lista.
- **Instrucciones paso a paso:** el texto se divide por líneas y se limpian títulos como "step 1" y numeraciones como "1." para numerar los pasos de forma uniforme.
- **Imágenes livianas:** las grillas usan la versión `/preview` de cada foto (~12 KB en lugar de ~125 KB); el detalle usa la foto completa.
- **El detalle recibe solo el id:** `filter.php` no trae ingredientes ni instrucciones, así que el detalle pide la receta completa con `lookup.php`.
- **SQLite:** una sola tabla `saved_meals`; ingredientes y pasos se guardan como texto JSON (Gson), porque siempre se lee la receta completa. Consultas parametrizadas (`?`) para evitar inyección SQL.
- **Pestañas con `show` / `hide`:** al cambiar de pestaña se conserva la búsqueda, la categoría y el scroll, sin volver a llamar a la API.
- **Apertura sin saltos:** el splash del sistema (`core-splashscreen`) solo admite un ícono centrado; la bienvenida en Compose arranca con el mismo fondo y el logo en el mismo tamaño y lugar, y recién ahí anima el nombre, así se ve como una sola transición.
- **Una sola paleta y tipografía:** `colors.xml` y `type.xml` definen colores y fuentes para las pantallas XML; el tema de Compose lee esos mismos colores y usa las mismas fuentes (incluidas en `res/font`, funcionan sin internet).

---

## API utilizada

Base: `https://www.themealdb.com/api/json/v1/1/`

| Endpoint | Uso |
|---|---|
| `categories.php` | Chips de categorías |
| `filter.php?c={categoría}` | Recetas de una categoría |
| `search.php?s={nombre}` | Búsqueda por nombre |
| `filter.php?i={ingrediente}` | Búsqueda por ingrediente |
| `lookup.php?i={id}` | Detalle completo de una receta |

---

## Tecnologías

Kotlin · MVVM · ViewModel + LiveData · Coroutines · Retrofit 3 + Gson · Picasso · RecyclerView + ViewBinding · Fragments · Jetpack Compose (Material 3) · SQLite (`SQLiteOpenHelper`) · Core SplashScreen

Fuentes: [Fraunces](https://fonts.google.com/specimen/Fraunces) y [DM Sans](https://fonts.google.com/specimen/DM+Sans) (Google Fonts, licencia OFL).

---

## Cómo ejecutarla

1. Clonar el repositorio y abrirlo con **Android Studio**.
2. Esperar la sincronización de Gradle.
3. Ejecutar en un emulador o dispositivo con **Android 7.0 (API 24) o superior** y conexión a internet.

No requiere API key: TheMealDB ofrece la clave pública `1` para desarrollo.
