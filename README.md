# Autoparts POS (Swing)

Punto de venta para una **refaccionaria y taller automotriz**, desarrollado en Java con Swing como
**proyecto final en equipo** de la materia de Programación Orientada a Objetos.

> **Estado:** primera entrega integrada. Vista, modelo, persistencia y controlador están completos y
> el sistema compila y se ejecuta con `controlador.Main`.

## De qué trata

El sistema permite a un cajero:

- Capturar el vehículo del cliente (marca, modelo y año) y validar qué refacciones son compatibles (RF-01, RF-02).
- Buscar productos por código o nombre (RF-11).
- Agregar refacciones nuevas, piezas reconstruidas y fluidos por litro o galón (RF-04, RF-07).
- Cobrar o anular el cargo por casco y emitir vales de reembolso (RF-05, RF-06).
- Confirmar la venta, descontar existencias y generar el comprobante desglosado (RF-08, RF-09).
- Canjear un vale una sola vez (RF-10) y cancelar una nota sin tocar el almacén (RF-13).
- Avisar cuando un producto baja de su existencia mínima (RF-14).

## Arquitectura

El proyecto está dividido en capas, con un contrato claro entre ellas:

```
┌──────────────┐   EventosVista    ┌──────────────────┐   métodos   ┌──────────────┐
│    Vista     │ ────────────────► │   Controlador    │ ──────────► │    Modelo    │
│ (Swing, GUI) │ ◄──────────────── │ (decide y avisa) │ ◄────────── │  (reglas)    │
└──────────────┘   IVistaVentas    └────────┬─────────┘   datos     └──────────────┘
                                            │ Repositorio
                                            ▼
                                   ┌────────────────────┐
                                   │    Persistencia    │
                                   │ (archivos, java.io)│
                                   └────────────────────┘
```

- **Vista** (`src/vista`): solo interfaz gráfica, sin reglas de negocio. Avisa al controlador lo que
  hace el usuario y se dibuja con lo que el controlador le manda.
- **Controlador** (`src/controlador`): recibe los 7 eventos, consulta el modelo y devuelve a la vista
  los datos ya listos (existencias, estados de compatibilidad, totales).
- **Modelo** (`src/modelo`): productos (herencia y polimorfismo), vehículo, nota, renglones, vales,
  catálogo y excepciones propias.
- **Persistencia** (`src/persistencia`): guarda el catálogo y los comprobantes en la carpeta `datos/`
  con flujos de `java.io` decorados.
- **`IVistaVentas`**: contrato entre vista y controlador. No se modifica sin avisar a todo el equipo.

### Conceptos de POO que se aplican

- **Herencia y polimorfismo:** `Producto` (abstracta) con `RefaccionNueva`, `PiezaReconstruida` y `Fluido`.
- **Excepciones propias:** `ReglaNegocioException` y sus hijas `NoCompatibleException`,
  `SinExistenciaException` y `DatoInvalidoException`.
- **Miembros static:** contadores de folio en `NotaVenta` (`V-0001`…) y `ValeReembolso` (`VR-0001`…).
- **Patrón Observer:** `Catalogo` avisa a `ObservadorCatalogo` cuando cambia una existencia, y el
  controlador redibuja las tarjetas sin que el modelo conozca la vista.
- **Persistencia:** interfaz `Repositorio` implementada por `RepositorioArchivo` (serialización y flujos decorados).

## Estructura

```
src/
├── vista/
│   ├── IVistaVentas.java        contrato vista-controlador
│   ├── VistaPOS.java            ventana principal (Swing)
│   └── DemoVista.java           controlador falso para probar la vista sola
├── controlador/
│   ├── ControladorVentas.java   atiende los 7 eventos de la ventana
│   └── Main.java                arma las capas y abre la ventana
├── modelo/
│   ├── Producto.java            clase abstracta
│   ├── RefaccionNueva.java      garantía de 12 meses
│   ├── PiezaReconstruida.java   cargo por casco y garantía de 6 meses
│   ├── Fluido.java              por litro o galón, uso universal
│   ├── Vehiculo.java            marca, modelo y año
│   ├── Catalogo.java            productos de ejemplo, búsqueda y Observer
│   ├── ObservadorCatalogo.java  interfaz del patrón Observer
│   ├── LineaVenta.java          renglón de la nota
│   ├── NotaVenta.java           nota, totales y comprobante
│   ├── ValeReembolso.java       vale de casco
│   └── *Exception.java          excepciones de negocio
└── persistencia/
    ├── Repositorio.java         contrato para guardar y cargar
    ├── RepositorioArchivo.java  guarda en archivos (java.io)
    └── PersistenciaException.java
```

## Cómo compilar y ejecutar

Requiere JDK 8 o superior. Desde la raíz del proyecto:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out controlador.Main
```

Sin `find` (por ejemplo en Windows):

```bash
javac -encoding UTF-8 -d out src/vista/*.java src/modelo/*.java src/persistencia/*.java src/controlador/*.java
java -cp out controlador.Main
```

Al confirmar una venta se crea la carpeta `datos/` con `catalogo.dat` (existencias actualizadas) y un
`.txt` por comprobante en `datos/comprobantes/`. Esa carpeta no se sube a Git.

## En NetBeans

1. **New Project → Java with Ant → Java Application**, sin crear clase principal.
2. Copiar las carpetas `vista`, `modelo`, `persistencia` y `controlador` dentro de `src`.
3. **Properties → Run → Main Class → `controlador.Main`**.
4. **Run Project**.

## Equipo

| Integrante | Parte |
|---|---|
| Ezequiel Aranda Loria | Productos, catálogo, excepciones, Observer y persistencia (`modelo` y `persistencia`) |
| Carlos Elian Peniche Sel | Venta y vales (`LineaVenta`, `NotaVenta`, `ValeReembolso`) |
| Saulo Isaí Sánchez Sánchez | Controlador y ensamble (`ControladorVentas`, `Main`) |
| Paloma Guadalupe Nauat Och | Interfaz gráfica (`IVistaVentas`, `VistaPOS`, `DemoVista`) |

`IVistaVentas` es el contrato que une la vista con el resto de las partes.

## Acuerdos del equipo

- No modificar `IVistaVentas` ni `VistaPOS` sin avisar a todos.
- Cada integrante sube sus cambios desde su propia cuenta de GitHub.
- Antes de empezar: `git pull`. Al terminar: commit y push.

## Materia

Programación Orientada a Objetos · Proyecto final · 2026
