# Autoparts POS (Swing)

Punto de venta para una **refaccionaria y taller automotriz**, desarrollado en Java con Swing como **proyecto final en equipo** de la materia de Programación Orientada a Objetos.

> Estado: primera entrega. La vista está terminada y se puede probar con `DemoVista`; falta integrar el controlador real.

## De qué trata

El sistema permite a un cajero:

- Capturar el vehículo del cliente (marca, modelo y año) y validar qué refacciones son compatibles.
- Buscar productos por código o nombre.
- Agregar productos a una nota de venta: refacciones nuevas, piezas reconstruidas y fluidos/lubricantes.
- Manejar el cargo por casco en piezas reconstruidas y canjear vales de reembolso.
- Confirmar la venta y generar el comprobante.

## Arquitectura

El proyecto está dividido entre dos equipos de trabajo, con un contrato claro entre ellos:

```
┌──────────────┐   EventosVista    ┌────────────────┐
│    Vista     │ ────────────────► │  Controlador   │
│ (Swing, GUI) │ ◄──────────────── │ (reglas de     │
└──────────────┘   IVistaVentas    │  negocio)      │
                                   └────────────────┘
```

- **Vista** (`src/vista`): solo interfaz gráfica, sin reglas de negocio. Avisa al controlador lo que hace el usuario.
- **Controlador / modelo**: decide compatibilidad, existencias, cargos y totales. Solo conoce la interfaz `IVistaVentas`, nunca los componentes Swing.
- **`IVistaVentas`**: es el contrato entre ambos. Si algo cambia ahí, hay que avisar a los dos equipos.

## Estructura

```
src/
└── vista/
    ├── IVistaVentas.java   contrato vista-controlador
    ├── VistaPOS.java       ventana principal (Swing)
    └── DemoVista.java      controlador falso para probar la vista sola
```

## Cómo compilar y ejecutar

Requiere JDK 8 o superior.

```bash
mkdir -p out
javac -d out src/vista/*.java
java -cp out vista.DemoVista
```

## Equipo

| Integrante | Equipo | Rol |
|------------|--------|-----|
| _(nombre)_ | Vista | Interfaz gráfica |
| _(nombre)_ | Vista | Interfaz gráfica |
| _(nombre)_ | Código | Controlador y reglas de negocio |

_Completar con los nombres del equipo._

## Materia

Programación Orientada a Objetos · Proyecto final · 2026
