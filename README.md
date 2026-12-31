# Homestead

Mod de Fabric (Minecraft 26.3, Java 25) de mobiliario y decoración: 115 muebles entre sillas, mesas conectables, sofás modulares, cómodas, cortinas, mecedora, cama colonial, armario, nevera, televisor, lámpara, hamaca y mesa de carpintería, y piezas para el baño, el salón, la cocina, el dormitorio y la calle.

## Maderas y colores

- **Silla, mesa y cómoda**: el original y una por cada madera (abeto, abedul, jungla, acacia, roble oscuro, roble pálido, cerezo, mangle, álamo, bambú, carmesí y distorsionada). Los tablones deciden cuál sale; el roble y los tablones de otros mods dan el original.
- **Sofá y cortina**: uno por cada color de lana. También se tiñen ya hechos: cualquier sofá o cortina más un tinte. El sofá vinotinto se hace con remolacha y la cortina índigo con lapislázuli.
- Las mesas de distinta madera y los sofás de distinto color se unen entre sí.
- Los ids son `<mueble>_<madera o color>`, como `chair_spruce` o `sofa_red`. Los de siempre no cambiaron.

Todo sale de `python3 tools/build_variants.py`; la lista está en `core/FurnitureVariants`.

## Muebles sueltos

| Mueble | Id | Receta | Qué hace |
|---|---|---|---|
| Mecedora | `mecedora` | 4 tablones, caña de azúcar y 2 palos | Sienta como la silla |
| Cama colonial | `cama_colonial` | 4 tablones y 3 lanas de cualquier color | Se duerme en ella |
| Armario | `armario` | 2 cómodas, una sobre otra | Dos bloques de alto, 54 casillas |
| Nevera | `nevera` | 7 lingotes de hierro, cofre y bloque de nieve | Dos bloques de alto, 27 casillas |
| Televisor viejo | `televisor` | 4 tablones, 2 pepitas de hierro, panel de cristal y redstone | Se prende y se apaga; prendido da luz 8 |
| Lámpara de mesa | `lampara` | Lana, antorcha y ladrillo | Se prende y se apaga; prendida da luz 14 |

La cama funciona como la de vanilla: guarda el punto de reaparición, los aldeanos la usan como casa y explota en el Nether y el End. No sale en la mesa de carpintería, que solo usa un material por mueble.

El armario y la nevera se abren desde cualquiera de sus mitades y sueltan su contenido al romperlos. Las texturas y modelos salen de `python3 tools/build_furniture.py`.

## Muebles por habitación

Son 31 piezas, todas con receta. Se colocan mirando hacia ti, salvo la bañera, que se extiende hacia delante.

| Habitación | Piezas |
|---|---|
| Baño | `banera`, `inodoro`, `lavabo`, `ducha`, `plato_ducha`, `mampara_ducha`, `espejo`, `toallero`, `alfombra_bano`, `armario_bano` |
| Salón | `mesa_centro`, `estanteria`, `mueble_tv`, `televisor_plano`, `lampara_pie`, `cuadro_paisaje`, `cuadro_abstracto`, `planta_interior`, `chimenea` |
| Cocina | `encimera`, `fregadero`, `cocina`, `campana_extractora`, `armario_cocina`, `taburete` |
| Dormitorio y estudio | `mesita_noche`, `escritorio` |
| Luces | `lampara_techo`, `aplique` |
| Calle y parque | `banco_parque`, `papelera` |

- **Bañera**: un clic la llena, otro te mete en ella, y agachado se vacía.
- **Inodoro, taburete y banco**: un clic para sentarse. Agachado, el inodoro tira de la cadena.
- **Lavabo, fregadero y ducha**: un clic abre o cierra el grifo. Con un cubo o un frasco vacío, lo llena. La ducha abierta apaga a quien esté ardiendo.
- **Guardan objetos**: armarios de baño y de cocina, estantería, mueble de TV, encimera, mesita, escritorio y papelera. La papelera no borra lo que se tira.
- **Cocina**: funciona como el ahumador, con las mismas recetas y combustible.
- **Se encienden con un clic**: lámparas, aplique, televisor, campana y chimenea. La chimenea es decorativa y no quema.
- El espejo no refleja.

## Estructura

| Paquete | Contenido |
|---|---|
| `core/` | Lógica pura sin `net.minecraft`, con pruebas JUnit: `SeatValidator`, `SofaShapeCalculator`, `TableConnectionCalculator` |
| `mixin/` | `PoiTypesInvoker`: permite añadir camas a las que buscan los aldeanos |
| raíz | `Homestead` (entrypoint), `VillagerBeds` (la cama como casa de aldeano) y los registros `ModEntities`, `ModBlocks`, `ModBlockEntities` y `ModMenus` |
| `block/` | `ChairBlock`: silla orientable que sienta al usarla (clic derecho con la mano vacía); `TableBlock`: mesa que se conecta con sus vecinas; `SofaBlock`: sofá modular que sienta; `DrawerBlock`: cómoda con inventario; `CurtainBlock`: cortina que se abre y se cierra; `CarpentryTableBlock`: abre el menú de carpintería; `RockingChairBlock`: mecedora; `ColonialBedBlock`: cama colonial; `TallCabinetBlock`: armario y nevera; `SwitchableBlock`: lámpara y televisor; `DecorBlock` y sus variantes (`SeatBlock`, `ToiletBlock`, `TapBlock`, `ShowerBlock`, `CabinetBlock`…): muebles por habitación, registrados en `RoomBlocks` y con recursos de `tools/build_rooms.py`; `BathtubBlock`: bañera |
| `block/entity/` | `DrawerBlockEntity`: inventario de la cómoda, el armario y la nevera |
| `menu/` | `CarpentryMenu`: menú de la mesa de carpintería |
| `entity/` | `SeatEntity`: asiento invisible, no persistente |
| `client/` | Código exclusivo de cliente: renderer vacío del asiento y `CarpentryScreen` |

## Silla

- Receta: 4 tablones (cualquier madera) y 2 palos, en forma de silla.
- Se rompe con hacha y se obtiene en la pestaña *Bloques funcionales*.
- El servidor valida alcance, que no esté ocupada y que el espacio de encima esté libre.

## Sillas Rimax

- `silla_rimax_blanca`, `silla_rimax_roja` y `silla_rimax_azul`. Sientan como la silla de madera.
- Resisten cualquier explosión, salvo que se desactive en la configuración.

## Hamaca

- `hamaca`, de dos bloques. De noche o en tormenta duerme hasta el amanecer **sin cambiar el punto de reaparición**. De día, o agachado, solo mece.
- No deja dormir fuera del Overworld ni con monstruos cerca. En multijugador hace falta que todos descansen en hamacas.

Las Rimax y la hamaca estaban en `puebloyparamo` 1.x. Los mundos guardados con esos ids cargan solos (`LegacyIds`). No se puede combinar con `puebloyparamo` anterior a 2.0.0.

## Configuración

`config/homestead.json` se crea en el primer arranque. Un archivo dañado se guarda como `.bak` y se regenera.

| Clave | Por defecto | Qué hace |
|---|---|---|
| `enableRimaxExplosionImmunity` | `true` | Las sillas Rimax resisten las explosiones |

## Mesa

- Receta: 3 tablones (cualquier madera) y 2 palos.
- Se conecta con otras mesas al norte, este, sur y oeste, y solo conserva las patas de las esquinas que quedan al descubierto: una tira de mesas tiene patas solo en los extremos.
- En una L, una T o una cruz también hay pata en cada esquina interior; un rectángulo no lleva patas en medio.
- En las mesas colocadas antes de este cambio, la pata interior aparece al poner o quitar una mesa a su lado.
- Las conexiones se calculan en `core/TableConnectionCalculator` y las cajas en `core/TableShape`.

## Sofá

- Receta: 4 lanas del mismo color y 2 tablones.
- Se orienta como la silla: el que se sienta mira hacia donde mirabas al colocarlo. Cada pieza sienta a un jugador.
- Se une a los sofás vecinos que miran igual a izquierda y derecha (izquierda y derecha, vistas desde el asiento):

| Forma | Cuándo | Piezas |
|---|---|---|
| `single` | sin vecinos | respaldo y dos reposabrazos |
| `straight` | vecinos a ambos lados | respaldo |
| `end_left` / `end_right` | vecino solo en el lado contrario | respaldo y reposabrazos del lado libre |
| `inner_left` / `inner_right` | sofá perpendicular **delante** (L, esquina cóncava) | respaldo y pared del lado de la esquina |
| `outer_left` / `outer_right` | sofá perpendicular **detrás** (esquina convexa) | pared del lado de la esquina y reposabrazos del otro |

- Una pieza en medio de una fila nunca se convierte en esquina.
- La lógica está en `core/SofaShapeCalculator` y `core/SofaBoxes`; los modelos JSON repiten esas cajas y una prueba comprueba que coinciden.

## Cómoda (cajones)

- Receta: 8 tablones (cualquier madera) alrededor de un cofre.
- El frente mira hacia quien la coloca. Con la mano vacía abre un inventario de 3 filas (27 casillas) con la pantalla del baúl de vanilla.
- El contenido se guarda con el mundo y se suelta al romperla; la cómoda en sí no conserva los objetos al recogerla.
- Tamaño fijo, no configurable: no hay nada que pueda cargar el tick del servidor.

## Cortina

- Receta: 3 palos y 6 lanas del mismo color dan 3 cortinas.
- El paño queda pegado al lado opuesto a quien la coloca. Con la mano vacía se abre (el paño se recoge en dos haces a los lados) o se cierra.
- Abre o cierra también las cortinas apiladas encima y debajo que miran igual, hasta 16 en cada dirección.
- No tiene colisión: se atraviesa.

## Mesa de carpintería

- Receta: 3 tablones arriba, un lingote de hierro en el centro y 4 palos a los lados y abajo.
- Con la mano vacía abre un menú propio, parecido al de la mesa de corte: una casilla de entrada, una de resultado y la lista de muebles que se pueden hacer con lo que haya en la entrada. Un clic en la lista elige el mueble; al retirar el resultado se gasta el material. Con mayús se fabrica hasta agotar el material.
- Tablones y lana son los dos materiales. Cada mueble sale de un solo material y su coste está en `core/CarpentryCatalog`:

| Mueble | Material | Coste |
|---|---|---|
| Silla | tablones | 3 |
| Mesa | tablones | 4 |
| Cómoda | tablones | 6 |
| Sofá | lana | 5 |
| Cortina | lana | 2 |
| Mecedora | tablones | 5 |
| Armario | tablones | 12 |

- La silla, la mesa, la cómoda, el sofá y la cortina salen en la madera o el color de lo que se ponga en la entrada.

- El servidor comprueba cada clic de la lista contra lo que hay en la entrada: un índice inventado por un cliente se rechaza.
- El catálogo está en código, no en recetas de datapack, así que de momento no se puede cambiar con un datapack. Los muebles también se pueden hacer a mano con sus recetas normales.

## Traducciones

`assets/homestead/lang/en_us.json` es la base obligatoria; `es_es`, `es_co`, `es_mx` y `es_ar` tienen las mismas claves, y una prueba lo comprueba.

## Límites

| Parámetro | Valor |
|---|---|
| Distancia para sentarse | alcance de bloques del jugador + 1 bloque de margen (5,5 en supervivencia), medida del ojo al centro del bloque |
| Distancia de interacción máxima (tope duro) | 8,0 bloques, aunque el alcance pedido sea mayor |

## Desarrollo

```bash
./gradlew test
```

## Licencia

CC0-1.0.
