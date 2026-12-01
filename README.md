# App UTEQ con ListView y Supabase

Tarea de Aplicaciones Móviles (Ingeniería en Software, UTEQ).

La app muestra noticias, videos y la revista mensual de la UTEQ. Los datos se leen desde Supabase y se muestran en ListView con adaptadores propios.

Tiene tres pantallas:

- Noticias: últimas noticias de la página de la UTEQ.
- Videos: resúmenes semanales del canal de YouTube.
- Revista: ediciones de la revista mensual en PDF.

## Tecnologías

- Kotlin y layouts XML
- ListView con BaseAdapter
- Supabase (supabase-kt, Postgrest)
- Glide para las imágenes

## Cómo ejecutarlo

1. Clonar el repositorio y abrirlo en Android Studio.
2. En el archivo `local.properties` agregar:

```
SUPABASE_URL=https://tu-proyecto.supabase.co
SUPABASE_KEY=tu_key
```

3. Ejecutar la app en el emulador.

Las tablas de Supabase necesitan una política que permita SELECT al rol `anon`.

## Capturas

<img src="docs/capturas/noticias.png" width="250"> <img src="docs/capturas/videos.png" width="250"> <img src="docs/capturas/revistas.png" width="250">

## Autor

Anthony Celleri
