-- ============================================================================
-- Imágenes reales para "Revista Mensual UTEQ" y "Resúmenes en video".
-- Ejecutar completo en Supabase > SQL Editor > New query > Run.
-- No borra ninguna fila.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1) REVISTAS: portadas (.webp) y PDF oficiales de https://www.uteq.edu.ec
--    Reemplaza los datos de ejemplo (ejemplo-AAAA-MM / picsum.photos) por las
--    ediciones reales de octubre 2025 a octubre 2026. Si falta la fila de
--    algún mes, la inserta. La fila de noviembre 2026 (edición que aún no
--    existe) se queda como está y la app la oculta.
-- ----------------------------------------------------------------------------

with ediciones (anio, mes, mes_url, mes_pdf) as (
    values
        (2026, 10, 'octubre',    'Octubre'),
        (2026,  9, 'septiembre', 'Septiembre'),
        (2026,  8, 'agosto',     'Agosto'),
        (2026,  7, 'julio',      'Julio'),
        (2026,  6, 'junio',      'Junio'),
        (2026,  5, 'mayo',       'Mayo'),
        (2026,  4, 'abril',      'Abril'),
        (2026,  3, 'marzo',      'Marzo'),
        (2026,  2, 'febrero',    'Febrero'),
        (2026,  1, 'enero',      'Enero'),
        (2025, 12, 'diciembre',  'Diciembre'),
        (2025, 11, 'noviembre',  'Noviembre'),
        (2025, 10, 'octubre',    'Octubre')
),
datos as (
    select
        anio,
        mes,
        'Revista Mensual UTEQ' as titulo,
        'https://www.uteq.edu.ec/assets/images/newspapers/portada-revista-universitaria-'
            || mes_url || '-' || anio || '-uteq.webp' as imagen_url,
        'https://www.uteq.edu.ec/revista-uteq/' || anio || '/Edicion-' || mes_pdf || '.pdf' as enlace
    from ediciones
),
actualizadas as (
    update public.revistas r
       set titulo     = d.titulo,
           imagen_url = d.imagen_url,
           enlace     = d.enlace
      from datos d
     where r.anio = d.anio
       and r.mes  = d.mes
    returning r.anio, r.mes
)
insert into public.revistas (titulo, imagen_url, anio, mes, enlace)
select d.titulo, d.imagen_url, d.anio, d.mes, d.enlace
  from datos d
 where not exists (
        select 1 from actualizadas a where a.anio = d.anio and a.mes = d.mes
 );

-- ----------------------------------------------------------------------------
-- 2) VIDEOS: miniatura 16:9 en alta resolución (sin franjas negras).
--    https://img.youtube.com/vi/<id>/hqdefault.jpg  ->  .../maxresdefault.jpg
--    Solo afecta a los videos reales que ya usan miniatura de YouTube.
-- ----------------------------------------------------------------------------
update public.videos_youtube
   set imagen_url = replace(imagen_url, '/hqdefault.jpg', '/maxresdefault.jpg')
 where imagen_url like 'https://img.youtube.com/vi/%/hqdefault.jpg';

-- ----------------------------------------------------------------------------
-- Comprobación: 10 revistas con portada .webp y PDF, y videos con maxres.
-- ----------------------------------------------------------------------------
select id, titulo, anio, mes, imagen_url, enlace
  from public.revistas
 where enlace like 'https://www.uteq.edu.ec/revista-uteq/%'
 order by anio desc, mes desc
 limit 10;

select id, titulo, fecha_publicacion, imagen_url
  from public.videos_youtube
 where enlace like 'https://www.youtube.com/%'
   and enlace not like '%/results?%'
 order by fecha_publicacion desc, id desc
 limit 10;
