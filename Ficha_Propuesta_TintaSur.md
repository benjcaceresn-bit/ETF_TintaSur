# Ficha de propuesta de caso de negocio

**Asignatura:** DSY1102 - Evaluación Final Transversal
**Integrantes:** Benjamin Caceres y Jean Pierre (completar apellido)

---

## Nombre del negocio y descripción

TintaSur es una imprenta chica que hace trabajos de gran formato (lonas y vinilos), papelería (volantes, tarjetas, afiches) y estampado en poleras, polerones y gorros. Hoy anotan las órdenes en una planilla y eso les trae problemas: códigos repetidos, precios distintos para trabajos parecidos y no saber en qué etapa va cada pedido. Necesitan una aplicación de escritorio para registrar las órdenes, ver su estado y calcular cuánto cuesta cada una.

## Elemento principal, datos comunes y tipos (C1)

El elemento principal es la **orden de impresión**. Todas tienen código, fecha de ingreso, descripción, cantidad (de 1 a 1.000 unidades) y estado. Hay tres tipos:

- **Gran formato:** ancho (50 a 500 cm), alto (50 a 300 cm) y material (lona, vinilo o tela banner).
- **Papelería:** formato (A5, A4 o A3), tipo de papel (bond, couché o kraft) y si se imprime por una cara o doble cara.
- **Textil:** prenda (polera, polerón o gorro) y cantidad de colores del estampado (de 1 a 6).

## Valor calculado y regla de cada tipo (C2)

El valor calculado es el **precio de la orden**. Cada tipo lo calcula a su manera:

- **Gran formato:** área en m² por el precio del material por la cantidad. Lona $8.000 el m², vinilo $12.000 y tela banner $10.000.
- **Papelería:** precio por unidad según el formato (A5 $60, A4 $100, A3 $180). Si es doble cara sube un 50 %, se multiplica por la cantidad y, si el papel es couché, se le suma un 20 % al total.
- **Textil:** precio de la prenda más $800 por cada color, todo por la cantidad, más $15.000 fijos de matricería. Polera $4.500, polerón $9.000 y gorro $3.500.

**El precio es un número entero en pesos chilenos** (sin decimales), y así se guarda y se muestra (por ejemplo `$24.000`).

**Cómo se redondea:** las cuentas se hacen con decimales y se redondea **una sola vez, al final**, al peso más cercano (si queda justo en 0,5, sube). Esto se nota sobre todo en gran formato, porque el área en m² casi nunca es exacta. Ejemplo: una lona de 123 x 77 cm son 0,9471 m², y 0,9471 x $8.000 = $7.576,8, que queda en **$7.577**. En papelería y textil el resultado ya sale entero, pero pasa por el mismo redondeo final.

## Comportamiento común y tipos que lo comparten (C3)

Una interfaz llamada **`Cotizable`**, con un único método: **`generarDetalleCotizacion()`**, que devuelve un texto con el detalle de la orden. Lo implementan los tres tipos y cada uno arma el texto con sus propios datos (medidas y material, formato y papel, o prenda y colores).

**Dónde se muestra en la aplicación:** en la vista principal, al seleccionar una orden de la tabla aparece debajo un panel llamado "Cotización" con ese detalle y el precio de la orden.

## Entidad relacionada y sus datos (C4)

**Cliente**, con RUT, nombre o razón social, teléfono (9 dígitos) y correo. Un cliente puede tener varias órdenes. Todos los datos son ficticios.

## Identificador único: formato y ejemplos (C5)

Dos letras según el tipo, un guion y cuatro dígitos: `GF-` para gran formato, `PA-` para papelería y `TX-` para textil. Ejemplos válidos: `GF-0123` y `TX-0457`. No se repite y no se puede cambiar una vez registrado.

## Valores del estado, en orden (C6)

Cotizada, En producción, Lista y Retirada. Al registrar una orden queda en Cotizada.

## Validaciones

Antes de guardar, la aplicación revisa lo siguiente y, si algo está mal, muestra un mensaje que dice qué hay que corregir:

- **Campos obligatorios:** tipo de orden, código, fecha de ingreso, descripción, cantidad, cliente (uno ya registrado o uno nuevo con RUT, nombre, teléfono y correo) y los datos propios del tipo elegido. No se aceptan campos vacíos ni con solo espacios.
- **RUT ficticio:** 7 u 8 dígitos, un guion y un dígito verificador (un número o la letra K). Ejemplos: `12345678-9` y `7654321-K`. Como los datos son ficticios, no se calcula el dígito verificador real, solo se revisa el formato.
- **Fecha de ingreso:** es obligatoria y **no puede ser posterior a hoy**. Por defecto aparece la fecha de hoy.
- **Código:** formato de dos letras, guion y cuatro dígitos, con el prefijo que corresponde al tipo (`GF-` para gran formato, etc.), y que no esté repetido.
- **Rangos y opciones:** cantidad de 1 a 1.000, ancho y alto dentro de sus medidas, colores de 1 a 6, y material, formato, papel y prenda solo de las listas definidas.
- **Cliente:** teléfono de exactamente 9 dígitos y correo con formato válido (con `@` y un dominio). El RUT no se puede repetir.
- **Datos numéricos:** si en un campo numérico se escribe algo que no es un número, se avisa en vez de guardar.

## Variantes sorteadas

- **R1, avance de estado:** el estado de una orden solo puede pasar al siguiente en el orden Cotizada, En producción, Lista y Retirada. Para eso hay un botón "Avanzar estado" en la vista principal; el formulario de edición no permite cambiar el estado. Una orden en estado Retirada no se puede editar ni eliminar (la aplicación avisa con un mensaje).
- **I3, filtro por tipo:** en la vista principal hay un selector con las opciones "Todos", "Gran formato", "Papelería" y "Textil". Se combina con la búsqueda en tiempo real: la tabla muestra solo las órdenes que cumplen los dos criterios a la vez.
