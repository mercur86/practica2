# TodoApp — Offline-First con Retrofit + Room + WorkManager

Aplicación Android que consume la API pública [JSONPlaceholder](https://jsonplaceholder.typicode.com/todos) con una arquitectura **offline-first**: los datos se cachean localmente en Room y se sincronizan en background mediante WorkManager.

## Arquitectura (Repository Pattern)

```
┌─────────────────────────────────────────────────────────┐
│                        UI Layer                          │
│  ┌─────────────────────────────────────────────────────┐ │
│  │  TodoListScreen (Compose)                          │ │
│  │  ├── OfflineBanner (cuando no hay red)             │ │
│  │  ├── Pull-to-refresh                               │ │
│  │  └── Snackbar con "Reintentar"                     │ │
│  └──────────────────┬──────────────────────────────────┘ │
│                     │ observa                            │
│  ┌──────────────────▼──────────────────────────────────┐ │
│  │  TodoViewModel                                      │ │
│  │  ├── StateFlow<List<TodoEntity>> todos              │ │
│  │  ├── StateFlow<Boolean> isOnline                    │ │
│  │  ├── SharedFlow<String> error                       │ │
│  │  └── refresh(), retry()                             │ │
│  └──────────────────┬──────────────────────────────────┘ │
├─────────────────────┼────────────────────────────────────┤
│                  Data Layer                              │
│  ┌──────────────────▼──────────────────────────────────┐ │
│  │  TodoRepository                                     │ │
│  │  ├── Offline-first: Room -> API -> actualiza Room   │ │
│  │  ├── Flow<List<TodoEntity>> desde Room SIEMPRE     │ │
│  │  └── refresh(): fetch API -> update Room            │ │
│  └──────┬─────────────────────────────┬────────────────┘ │
│         │                             │                  │
│  ┌──────▼──────┐            ┌─────────▼──────────┐      │
│  │  Room (DB)  │            │  Retrofit (API)     │      │
│  │  TodoDao    │            │  TodoApi            │      │
│  │  TodoEntity │            │  TodoDto            │      │
│  └─────────────┘            └─────────┬───────────┘      │
│                                       │                  │
│  ┌────────────────────────┐  ┌────────▼───────────┐      │
│  │  SyncWorker            │  │  JSONPlaceholder    │      │
│  │  (WorkManager c/15min) │  │  /todos             │      │
│  │  NetworkType.CONNECTED │  └────────────────────┘      │
│  └────────────────────────┘                              │
├──────────────────────────────────────────────────────────┤
│                    Util / System                          │
│  ┌──────────────────────────────────────────────────────┐ │
│  │  ConnectivityObserver                                │ │
│  │  ├── ConnectivityManager + NetworkCallback           │ │
│  │  └── Flow<Boolean> isOnline                          │ │
│  └──────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────┘
```

## Flujo offline-first

1. **App inicia** → `TodoRepository` expone un `Flow` desde Room
2. **Si Room está vacío** → fetch a la API → guarda en Room → UI se actualiza automáticamente
3. **Si Room tiene datos** → se muestran inmediatamente (sin llamar a la API)
4. **Pull-to-refresh** → fetch API → reemplaza datos en Room → Flow notifica cambios
5. **Sin conexión** → `ConnectivityObserver` detecta pérdida de red → `OfflineBanner` visible → Snackbar con error + botón "Reintentar"
6. **WorkManager** → cada 15 minutos (con `NetworkType.CONNECTED`) sincroniza en background

## Stack tecnológico

| Componente       | Librería                          |
|------------------|-----------------------------------|
| Lenguaje         | Kotlin                            |
| UI               | Jetpack Compose + Material3       |
| Base de datos    | Room + KSP                        |
| Red              | Retrofit 2 + Gson + OkHttp        |
| Background sync  | WorkManager                       |
| Conectividad     | ConnectivityManager + callbackFlow|
| Arquitectura     | MVVM + Repository Pattern         |

## Dependencias principales

```kotlin
// Retrofit
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")

// Room
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// WorkManager
implementation("androidx.work:work-runtime-ktx:2.9.0")

// Compose BOM
implementation(platform("androidx.compose:compose-bom:2024.01.00"))
```

## Endpoint consumido

```
GET https://jsonplaceholder.typicode.com/todos
```

Response:
```json
[
  {
    "userId": 1,
    "id": 1,
    "title": "delectus aut autem",
    "completed": false
  }
]
```

## Estructura del proyecto

```
app/src/main/java/com/practica/todoapp/
├── data/
│   ├── local/
│   │   ├── TodoEntity.kt
│   │   ├── TodoDao.kt
│   │   └── AppDatabase.kt
│   ├── remote/
│   │   ├── TodoDto.kt
│   │   ├── TodoApi.kt
│   │   └── RetrofitClient.kt
│   ├── mapper/
│   │   └── TodoMapper.kt
│   └── repository/
│       └── TodoRepository.kt
├── ui/
│   ├── component/
│   │   ├── TodoItem.kt
│   │   └── OfflineBanner.kt
│   ├── screen/
│   │   └── TodoListScreen.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── util/
│   └── ConnectivityObserver.kt
├── viewmodel/
│   └── TodoViewModel.kt
├── worker/
│   └── SyncWorker.kt
├── TodoApplication.kt
└── MainActivity.kt
```

## Capturas de pantalla

*(Agregar capturas mostrando el modo online y el banner offline)*

| Online | Offline |
|--------|---------|
| ![Online](screenshots/online.png) | ![Offline](screenshots/offline.png) |

## Licencia

Proyecto académico — Práctica 2, Maestría.
