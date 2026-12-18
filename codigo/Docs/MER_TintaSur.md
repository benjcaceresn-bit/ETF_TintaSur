# Modelo entidad-relación de TintaSur (3FN)

El diagrama se ve directamente en GitHub (usa Mermaid). El script que lo crea es `scripts/tintasur_mysql.sql`.

```mermaid
erDiagram
    CLIENTE ||--o{ ORDEN : "hace"
    TIPO_ORDEN ||--o{ ORDEN : "clasifica"
    ESTADO_ORDEN ||--o{ ORDEN : "indica el estado de"
    ORDEN ||--o| ORDEN_GRAN_FORMATO : "si es de gran formato"
    ORDEN ||--o| ORDEN_PAPELERIA : "si es de papeleria"
    ORDEN ||--o| ORDEN_TEXTIL : "si es textil"

    CLIENTE {
        varchar rut PK
        varchar nombre
        char telefono
        varchar correo
    }
    TIPO_ORDEN {
        int id_tipo PK
        varchar descripcion UK
    }
    ESTADO_ORDEN {
        int id_estado PK
        varchar descripcion UK
    }
    ORDEN {
        char codigo PK
        int id_tipo FK
        int id_estado FK
        varchar rut_cliente FK
        date fecha_ingreso
        varchar descripcion
        int cantidad
    }
    ORDEN_GRAN_FORMATO {
        char orden_codigo PK, FK
        decimal ancho_cm
        decimal alto_cm
        varchar material
    }
    ORDEN_PAPELERIA {
        char orden_codigo PK, FK
        varchar formato
        varchar papel
        boolean doble_cara
    }
    ORDEN_TEXTIL {
        char orden_codigo PK, FK
        varchar prenda
        int colores
    }
```

## Por qué está en tercera forma normal

- **1FN:** todas las columnas guardan un solo valor (no hay listas dentro de una celda) y cada tabla tiene clave primaria.
- **2FN:** las tablas de los tipos tienen como clave solo `orden_codigo`, y todo lo que guardan depende de esa clave completa.
- **3FN:** no hay datos que dependan de otro dato que no sea la clave. Por eso el tipo y el estado van en tablas aparte (`tipo_orden`, `estado_orden`) y no repetidos como texto en cada orden, y los datos del cliente están en `cliente` y no repetidos en cada orden.

## Por qué las órdenes se dividen en cuatro tablas

Cada tipo de orden tiene datos distintos (medidas, formato de papel, prenda). Si todo estuviera en una sola tabla, la mayoría de las columnas quedarían vacías (null) en cada fila. Con una tabla base (`orden`) para lo común y una tabla por tipo para lo propio, no sobra ninguna columna. Es el mismo diseño de la herencia en Java: `Orden` es la base y cada tipo la extiende.

## Relaciones

- Un **cliente** puede tener muchas órdenes; una orden es de un solo cliente (1 a muchos).
- Un **tipo** y un **estado** pueden estar en muchas órdenes (1 a muchos).
- Una **orden** tiene, como máximo, una fila en la tabla de su tipo (1 a 0 o 1). `ON DELETE CASCADE` borra esa fila cuando se elimina la orden.

## Reglas que controla la base

- `rut` con formato `12345678-9`, teléfono de 9 dígitos y código con formato `GF-0123`.
- Cantidad entre 1 y 1.000; ancho entre 50 y 500 cm; alto entre 50 y 300 cm; colores entre 1 y 6.
- Material, formato, papel y prenda solo con las opciones permitidas.

La regla de que la fecha de ingreso no sea posterior a hoy se valida en la aplicación, porque un `CHECK` de MySQL no puede usar la fecha actual.
