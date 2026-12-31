# Changelog

Todos los cambios notables de este mod se documentan aquí. El formato sigue
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el versionado, [SemVer](https://semver.org/lang/es/).

## [Unreleased]

### Added
- 31 muebles por habitación: baño (bañera, inodoro, lavabo, ducha…), salón, cocina, dormitorio y estudio, luces, y banco y papelera para la calle.
- Silla, mesa y cómoda en 12 maderas más, y sofá y cortina en los 16 colores. Los muebles guardados en los mundos no cambian.
- Teñir sofás y cortinas ya hechos.
- Cama colonial (`cama_colonial`): con cabecero tallado y manta tejida. Los aldeanos también duermen en ella.
- Mecedora, armario, nevera, televisor viejo y lámpara de mesa.
- Pestaña propia en el inventario creativo.
- Ocho logros.
- La mesa de carpintería da el mueble en la madera o el color de su entrada, y ofrece mecedora y armario.

### Changed
- Las mesas de distinta madera y los sofás de distinto color se unen entre sí.
- Los tablones y la lana dan ahora el mueble de su madera o color. El sofá vinotinto y la cortina índigo se hacen tiñendo con remolacha y lapislázuli.

### Fixed
- La mesa de carpintería tiene receta propia: antes usaba la de la mesa de herrería del juego.
- En español de España, el logro del televisor dice «Enciende».
- Las mesas en forma de L, T o cruz no tenían pata en la esquina interior.
- La lluvia y la nieve atravesaban los muebles en 26.3. Las cortinas las siguen dejando pasar.
- Los aldeanos y animales ya no intentan atravesar los muebles: los rodean.
- Las sillas y los sofás no sentaban a nadie en 26.3: el juego ya no deja montar un tipo de entidad marcado con `noSave()`.
- Tablas de botín en el formato de 26.3.

### Added
- Sillas Rimax (blanca, roja y azul) y hamaca, que venían de `puebloyparamo`, con alias de sus ids antiguos y `config/homestead.json`. Mecerse agachado en la hamaca ahora funciona.
- Traducciones `es_co`, `es_mx` y `es_ar`.
- Al levantarse, el jugador baja al primer hueco libre junto al asiento.
- `Seats` da 1 bloque de margen sobre el alcance del jugador al sentarse, porque se mide hasta el centro del bloque; el tope duro de 8 bloques sigue acotándolo.
- `BlockShapes` comparte entre todos los bloques la conversión de cajas puras en formas de colisión, y `ChairBoxes` mueve a `core/` las cajas de la silla, con pruebas y una comprobación contra su modelo JSON.
- `CarpentryMenu` no fabrica con el doble clic (`canTakeItemForPickAll`) y `consumeCost` revalida el coste antes de gastar.
- Mesa de carpintería (`homestead:carpentry_table`) con menú propio (`CarpentryMenu`, `CarpentryScreen`): según el material de la entrada (tablones o lana) ofrece silla, mesa, cómoda, sofá o cortina, con coste por pieza. El servidor valida cada clic de la lista. Ítem, receta, loot table, tag de hacha, texturas y traducciones `en_us`/`es_es`.
- `CarpentryCatalog` (lógica pura, con pruebas): qué muebles se hacen con qué y cuánto cuestan; rechaza índices fuera de rango.
- Cortina (`homestead:curtain`): se abre y se cierra al usarla, junto con las apiladas encima y debajo (hasta 16 por lado), sin colisión. Ítem, receta, loot table, texturas y traducciones.
- `CarpentryBoxes` y `CurtainBoxes` (lógica pura, con pruebas), y pruebas que comprueban que sus modelos JSON coinciden.
- Cómoda con cajones (`homestead:drawer`): inventario de 27 casillas (`DrawerBlockEntity`), orientable, con la pantalla del baúl de vanilla; suelta su contenido al romperla. Ítem, receta, loot table, tag de hacha, dos texturas (frente y resto) y traducciones `en_us`/`es_es`.
- `DrawerBoxes` (lógica pura, con pruebas) y una prueba que comprueba que el modelo JSON coincide con ellas.
- Icono del mod, y la descripción de `fabric.mod.json` pasa a inglés y ahora se limita a lo que existe, con su traducción para Mod Menu en los archivos de idioma.
- Sofá (`homestead:sofa`): modular, con ocho formas (suelto, recto, dos extremos con reposabrazos, dos esquinas interiores y dos exteriores), cada pieza sienta a un jugador. Ítem, receta, loot table, tag de hacha, textura y traducciones `en_us`/`es_es`.
- `SofaBoxes` (lógica pura, con pruebas): cajas de cada forma de sofá. `Seats` comparte entre silla y sofá la validación y creación del asiento.
- `FurnitureResourcesTest` comprueba que las cajas de cada modelo de sofá coincidan con `SofaBoxes` y que `SofaShapeState` refleje todas las formas.
- Mesa (`homestead:table`): se conecta con las mesas vecinas en las cuatro direcciones y conserva solo las patas de las esquinas expuestas. Ítem, receta, loot table, tag de hacha, textura y traducciones `en_us`/`es_es`.
- `TableShape` (lógica pura, con pruebas): cajas del tablero y las patas según `TableConnectionCalculator`.
- Silla (`homestead:chair`): bloque orientable con colisión propia, ítem, receta, loot table, tag de hacha, textura y traducciones `en_us`/`es_es`. Al usarla sienta al jugador en un `SeatEntity` ligado al bloque.
- `BlockBox` (lógica pura, con pruebas): rotación de cajas de modelo para generar las formas de colisión por orientación.
- `FurnitureResourcesTest` comprueba que la silla y la mesa tengan blockstate, modelos, textura, receta, loot, tag y traducciones.
- Lógica pura de asientos (`SeatValidator`), sofás modulares (`SofaShapeCalculator`) y patas de mesa (`TableConnectionCalculator`), con pruebas.
- `SeatEntity` (`bindTo(BlockPos)` la liga a su bloque y se descarta si este desaparece) registrada como `homestead:seat`, con renderer vacío en el cliente, y los entrypoints `Homestead` y `HomesteadClient`.
- `README.md` y `CHANGELOG.md`.
