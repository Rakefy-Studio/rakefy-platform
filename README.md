# rakefy-platform

Base común de los proyectos de Rakefy Studio:

- [`rakefy-parent`](rakefy-parent/README.md): POM padre de los proyectos.
- [`rakefy-architecture-rules`](rakefy-architecture-rules/README.md): reglas ArchUnit de la arquitectura hexagonal.
- [`AGENTS.md`](AGENTS.md): normas comunes para agentes y desarrolladores. Es el original (`rakefy-platform/AGENTS.md`): cada proyecto copia sus secciones comunes en el `AGENTS.md` de su raíz y conserva su sección «Específico del proyecto».

Los dos módulos se publican en GitHub Packages (`Rakefy-Studio/rakefy-platform`).

## Conectar con local

1. Utiliza el token obtenido desde la bóveda bitwarden.
2. Guárdalo en `~/.m2/settings.xml`:

   ```xml
   <settings>
       <servers>
           <server>
               <id>github</id>
               <username>TU_USUARIO_GITHUB</username>
               <password>TU_TOKEN</password>
           </server>
       </servers>
   </settings>
   ```

3. Clona cualquier proyecto y compila: `mvn verify`.

## Publicar una versión

```
git tag v1.0.0
git push origin v1.0.0
```

El workflow `publish` publica los tres artefactos con la versión del tag. Después, sube esa versión en el `<parent>` de
cada proyecto.

## Desarrollo local

`mvn install` instala la versión `-SNAPSHOT` en `~/.m2` para probarla en un proyecto antes de publicarla.
