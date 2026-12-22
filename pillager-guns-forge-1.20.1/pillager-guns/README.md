# Pillager Guns (Forge 1.20.1)

Los Pillagers usan las armas de ewewukek's Musket Mod 1.5.4 en lugar de ballestas.

**Estado:** el código todavía no se ha compilado con Forge ni probado en el juego.

## Compilar en la nube (sin instalar nada)
1. Crea un repositorio en GitHub y sube todo el contenido de esta carpeta.
2. Comprueba que existe `.github/workflows/build.yml` (las carpetas con punto a veces
   se omiten; si falta, créalo con "Add file" y pega su contenido).
3. Pestaña **Actions** → **Compilar mod** → espera a que termine.
4. Descarga el artefacto `pillagerguns`; dentro está el JAR.

## Compilar en tu PC
1. Instala el JDK 17.
2. Copia `musketmod-1.20.1-forge-1.5.4.jar` en `libs/` (con ese nombre exacto).
3. Windows: `gradlew.bat build`. Linux/macOS: `./gradlew build`.
4. El JAR queda en `build/libs/`. La primera compilación descarga bastante y tarda.

## Instalar
En `mods/`: Forge 47.x, Musket Mod 1.5.4, Cloth Config (lo exige el Musket Mod) y este JAR.
En servidores, instálalos en el servidor y en los clientes.

## Configuración
`config/pillagerguns-common.toml` se crea al primer arranque. Reinicia tras editarlo.
Los pesos son relativos: 60/30/10 equivale a 60 %, 30 % y 10 %.
Daño, precisión y velocidad de recarga se ajustan en `config/musketmod.txt`.
Por defecto, los mobs hacen el 50 % del daño de cada arma.

## Lista de pruebas
- `/summon minecraft:pillager` varias veces: aparecen con armas de fuego.
- En supervivencia: cargan, disparan, hacen pausa y recargan.
- Raid (`/effect give @p minecraft:bad_omen` y entra en una aldea): todas las oleadas con armas.
- Guardar, salir y volver: conservan arma y munición.
- `minimo = 1`, `maximo = 1`: tras un disparo cambian a espada.

## Limitaciones
- Solo existe un tipo de munición (`musketmod:cartridge`), así que no se puede elegir otro.
- Distancia de combate (8 bloques), dispersión y pausa antes de disparar están fijas en el Musket Mod.
- Los Pillagers no pueden disparar bajo el agua.
- En las raids se pierden los encantamientos que las oleadas ponen a las ballestas.
- Al quedarse sin cartuchos, el arma se sustituye por una espada de hierro y ya no se puede recoger.
- Los Pillagers que ya existían en el mundo también se convierten al cargarse.
- El trabuco dispara 9 perdigones y puede herir a otros illagers cercanos.
