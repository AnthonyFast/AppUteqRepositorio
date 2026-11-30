# UTEQ Informa — App Android con ListView y Supabase

Aplicación nativa Android (Kotlin + vistas XML) que consulta y muestra información institucional de la
**Universidad Técnica Estatal de Quevedo (UTEQ)** desde una base de datos **Supabase**, usando el SDK
oficial de Kotlin y **ListView con adaptadores personalizados**.

> Asignatura: Aplicaciones Móviles — Ingeniería en Software (UTEQ).
> Tarea: *Desarrollo de una aplicación móvil Android con ListView y SDK Supabase* (individual).

## Pantallas

| Pantalla | Tabla | Contenido de cada ítem | Orden |
|---|---|---|---|
| **Noticias UTEQ** | `noticias` | categoría (con color), titular, portada, fecha y enlace «Leer noticia completa» | `fecha_publicacion` desc, `id` desc — 10 |
| **Resúmenes en video** | `videos_youtube` | título, miniatura con botón de play, fecha y enlace | `fecha_publicacion` desc, `id` desc — 10 |
| **Revista Mensual UTEQ** | `revistas` | portada a la izquierda; título, mes y año («Noviembre 2026») y enlace a la derecha | `anio` desc, `mes` desc — 10 |

- La navegación entre pantallas se hace con un `BottomNavigationView`.
- Tocar un enlace (o la portada del video/revista) abre el contenido con `Intent.ACTION_VIEW`
  (navegador, app de YouTube o visor de PDF).
- Deslizar hacia abajo recarga la lista; si falla la conexión se muestra un `Toast` y un botón **Reintentar**.

## Tecnologías

- Kotlin 2.4 · Android Gradle Plugin 9.5 · compileSdk/targetSdk 37 · minSdk 24
- Vistas XML (plantilla *Empty Views Activity*), **ListView + BaseAdapter + ViewHolder** (sin Compose ni RecyclerView)
- [supabase-kt](https://github.com/supabase-community/supabase-kt) 3.9.0 (BOM) — módulo `postgrest-kt` + motor `ktor-client-android`
- kotlinx.serialization (`@Serializable` / `@SerialName`)
- Corrutinas: `lifecycleScope` + `Dispatchers.IO`
- [Glide](https://github.com/bumptech/glide) 5 para imágenes (placeholder + imagen de error)
- Material Components 3 con los colores institucionales de la UTEQ

## Estructura

```
app/src/main/java/ec/edu/uteq/app/
├── MainActivity.kt              # BottomNavigationView + contenedor de fragments
├── models/Modelos.kt            # Noticia, VideoYoutube, Revista (data classes serializables)
├── data/
│   ├── SupabaseClient.kt        # Cliente Supabase singleton (lee BuildConfig)
│   └── UteqRepository.kt        # Consultas: order + limit(10)
├── adapters/                    # NoticiasAdapter, VideosAdapter, RevistasAdapter (BaseAdapter + ViewHolder)
├── ui/                          # BaseListaFragment + NoticiasFragment, VideosFragment, RevistasFragment
└── util/Utils.kt                # Formato de fecha en español, abrir enlaces, carga con Glide
app/src/main/res/
├── layout/                      # activity_main, fragment_lista, header_*, item_noticia, item_video, item_revista
├── drawable/                    # logo, iconos vectoriales, placeholder/error
└── values/                      # colors.xml, themes.xml, strings.xml
```

## Cómo ejecutar

1. Clona el repositorio y ábrelo en **Android Studio**.
2. Crea (o edita) el archivo `local.properties` en la raíz con tus credenciales de Supabase
   (este archivo **no** se sube a Git):

   ```properties
   SUPABASE_URL=https://TU-PROYECTO.supabase.co
   SUPABASE_KEY=tu_publishable_o_anon_key
   ```

   Gradle las expone como `BuildConfig.SUPABASE_URL` y `BuildConfig.SUPABASE_KEY`.
3. Sincroniza Gradle y ejecuta la app en un emulador o dispositivo con Internet (botón **Run ▶**).

Desde terminal:

```bash
./gradlew assembleDebug     # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug      # instala en el emulador/dispositivo conectado
```

### Políticas RLS necesarias

Las tablas deben permitir `SELECT` al rol `anon` (la publishable key usa ese rol):

```sql
alter table public.noticias       enable row level security;
alter table public.videos_youtube enable row level security;
alter table public.revistas       enable row level security;

create policy "lectura publica" on public.noticias       for select to anon using (true);
create policy "lectura publica" on public.videos_youtube for select to anon using (true);
create policy "lectura publica" on public.revistas       for select to anon using (true);
```

### Datos reales

La app muestra solo contenido oficial, filtrado por enlace:

- **Noticias:** `https://www.uteq.edu.ec/es/comunicacion/noticia/...`
- **Videos:** resúmenes semanales (#RSN) del canal @UTEQCHANNEL, publicados como Shorts: `https://www.youtube.com/shorts/...`
- **Revistas:** PDF en `https://www.uteq.edu.ec/revista-uteq/...`

El script [`supabase/imagenes_reales.sql`](supabase/imagenes_reales.sql) carga las portadas y PDF reales
de la revista, añade los 10 resúmenes semanales más recientes (RSN 316–325) y pasa las miniaturas de los
videos a alta resolución. Se ejecuta en el *SQL Editor* de Supabase.

## Capturas

| Noticias | Videos | Revista |
|---|---|---|
| ![Noticias](docs/capturas/noticias.png) | ![Videos](docs/capturas/videos.png) | ![Revista](docs/capturas/revistas.png) |

## Autor

Anthony Celleri — Ingeniería en Software, UTEQ · 2026
