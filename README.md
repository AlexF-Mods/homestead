# Homestead

Mod de Fabric (Minecraft 26.3, Java 25) de mobiliario y decoración: sillas funcionales, mesas conectables, sofás, cajones, cortinas y mesa de carpintería.

> **Estado: en desarrollo.** Todas las piezas anunciadas ya existen (silla, mesa, sofá, cómoda, cortinas y mesa de carpintería), pero solo están probadas con pruebas unitarias, no en el juego.

## Estructura

| Paquete | Contenido |
|---|---|
| `core/` | Lógica pura sin `net.minecraft`, con pruebas JUnit: `SeatValidator`, `SofaShapeCalculator`, `TableConnectionCalculator` |
| raíz | `Homestead` (entrypoint) y los registros `ModEntities`, `ModBlocks`, `ModBlockEntities` y `ModMenus` |
| `block/` | `ChairBlock`: silla orientable que sienta al usarla (clic derecho con la mano vacía); `TableBlock`: mesa que se conecta con sus vecinas; `SofaBlock`: sofá modular que sienta; `DrawerBlock`: cómoda con inventario; `CurtainBlock`: cortina que se abre y se cierra; `CarpentryTableBlock`: abre el menú de carpintería |
| `block/entity/` | `DrawerBlockEntity`: inventario de 27 casillas de la cómoda |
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
- Las conexiones se calculan en `core/TableConnectionCalculator` (cardinales) y las cajas en `core/TableShape`.
- Las esquinas interiores (formas en L) todavía no tienen pata propia: `calculateWithDiagonals` existe pero el bloque aún no consulta las diagonales.

## Sofá

- Receta: 4 lanas (cualquier color) y 2 tablones.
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

- Receta: 3 palos y 6 lana (cualquier color) dan 3 cortinas.
- El paño queda pegado al lado opuesto a quien la coloca. Con la mano vacía se abre (el paño se recoge en dos haces a los lados) o se cierra.
- Abre o cierra también las cortinas apiladas encima y debajo que miran igual, hasta 16 en cada dirección.
- No tiene colisión: se atraviesa.

## Mesa de carpintería

- Receta: 2 lingotes de hierro y 4 tablones.
- Con la mano vacía abre un menú propio, parecido al de la mesa de corte: una casilla de entrada, una de resultado y la lista de muebles que se pueden hacer con lo que haya en la entrada. Un clic en la lista elige el mueble; al retirar el resultado se gasta el material. Con mayús se fabrica hasta agotar el material.
- Tablones y lana son los dos materiales. Cada mueble sale de un solo material y su coste está en `core/CarpentryCatalog`:

| Mueble | Material | Coste |
|---|---|---|
| Silla | tablones | 3 |
| Mesa | tablones | 4 |
| Cómoda | tablones | 6 |
| Sofá | lana | 5 |
| Cortina | lana | 2 |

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
