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
-- 3) RESÚMENES SEMANALES: los 10 "Resumen Semanal de Noticias" más recientes
--    (RSN 316 a 325) del canal oficial @UTEQCHANNEL. Son Shorts; la app
--    muestra en "Videos" solo los enlaces /shorts/. No se duplican si el
--    script se ejecuta otra vez.
-- ----------------------------------------------------------------------------
insert into public.videos_youtube (titulo, imagen_url, fecha_publicacion, enlace)
select v.titulo,
       'https://i.ytimg.com/vi/' || v.video_id || '/maxresdefault.jpg',
       v.fecha::date,
       'https://www.youtube.com/shorts/' || v.video_id
  from (values
        ('RSN 325 · Aniversarios FCS y FCP',                                                  '2026-11-25', '5vVgZ-rJEp8'),
        ('RSN 324 · X Cohorte de imposición de cofias y brazales',                            '2026-11-16', 'mi7r_WqiOZY'),
        ('RSN 323 · UTEQ promueve la prevención de enfermedades en época de lluvias',         '2026-11-10', 'duByTit-264'),
        ('RSN 322 · ¡Bienvenidos al nuevo periodo académico!',                                '2026-10-26', '44zMEJMNO7s'),
        ('RSN 321 · Graduadas forman parte del programa internacional TOP de la Ohio State University', '2026-10-20', '5rAm0SeKdeI'),
        ('RSN 320 · UTEQ fortalece su estrategia de internacionalización',                    '2026-10-12', 'd6tGpG1xR5k'),
        ('RSN 319 · Vínculos de cooperación académica',                                       '2026-10-05', '8oNWgmnaZLo'),
        ('RSN 318 · Ya tenemos fechas de matrículas',                                         '2026-09-28', '3gaTOOwXH-I'),
        ('RSN 317 · UTEQ rumbo a la internacionalización',                                    '2026-09-22', 'zXYDwmMsVQs'),
        ('RSN 316 · La Facultad de Ciencias de la Ingeniería conmemoró su décimo octavo aniversario', '2026-09-15', 'zYzkZEFmxHw')
       ) as v(titulo, fecha, video_id)
 where not exists (
        select 1 from public.videos_youtube y
         where y.enlace = 'https://www.youtube.com/shorts/' || v.video_id
 );

-- ----------------------------------------------------------------------------
-- Comprobación: 10 revistas con portada .webp y PDF, y los 10 resúmenes RSN.
-- ----------------------------------------------------------------------------
select id, titulo, anio, mes, imagen_url, enlace
  from public.revistas
 where enlace like 'https://www.uteq.edu.ec/revista-uteq/%'
 order by anio desc, mes desc
 limit 10;

select id, titulo, fecha_publicacion, imagen_url
  from public.videos_youtube
 where enlace like 'https://www.youtube.com/shorts/%'
 order by fecha_publicacion desc, id desc
 limit 10;
