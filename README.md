# SmartMarket — Evaluación Integral Final

**ISIL · Grupo 7 · Ciencia de Datos e Inteligencia Artificial**

Curso de Algoritmo y Estructura de Datos Basados en Inteligencia Artificial · NRC 4682

Docente Wilder Julio Espinoza Bravo

SmartMarket simula la compra de productos en un supermercado con una sola caja. Dos clientes pueden elegir el mismo artículo cuando todavía hay existencias. Si el primero compra las últimas unidades, el segundo debe poder corregir su pedido sin que se descuente el resto de su carrito.

La aplicación usa **Java 21**, se ejecuta en español por consola y no requiere bibliotecas externas. Cada ejecución empieza con los 10 productos, las cantidades de estantería y almacén, la jerarquía de categorías y las 7 zonas de [DatosPrueba](src/smartmarket/DatosPrueba.java). Los clientes, las compras y las reposiciones se conservan en memoria hasta salir.

## Ejecución

### IntelliJ IDEA

1. Abre la raíz del proyecto y selecciona un **JDK 21** como SDK del proyecto. Usa UTF-8 para los archivos.
2. Marca `src` como *Sources Root* y `pruebas` como *Test Sources Root*.
3. Ejecuta [smartmarket.Main](src/smartmarket/Main.java). Para probar un módulo, ejecuta el método `main` de la clase correspondiente en [pruebas/smartmarket](pruebas/smartmarket).

### PowerShell

Ejecuta los comandos desde la raíz del repositorio. Si tu JDK está en otra carpeta, ajusta la variable `$bin` para que apunte a su directorio `bin`.

```powershell
$bin = 'C:\Program Files\Java\jdk-21.0.12.1\bin'
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
& "$bin\java.exe" -version
& "$bin\javac.exe" -version

$fuentes = (Get-ChildItem -Path src,pruebas -Recurse -Filter '*.java' -File).FullName
& "$bin\javac.exe" --release 21 -encoding UTF-8 -Xlint:all -d out $fuentes
if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación' }
& "$bin\java.exe" '-Dstdout.encoding=UTF-8' -cp out smartmarket.Main
```

Ejecuta las cinco pruebas después de compilar, en la misma sesión de PowerShell.

```powershell
foreach ($clase in 'PruebaInventario','PruebaCarrito','PruebaAtencion','PruebaNavegacion','PruebaIntegracion') {
    & "$bin\java.exe" '-Dstdout.encoding=UTF-8' -ea -cp out "smartmarket.$clase"
    if ($LASTEXITCODE -ne 0) { throw "Falló $clase" }
}
```

Los archivos de IntelliJ y la salida de compilación están excluidos por [`.gitignore`](.gitignore).

## Menú

| Opción | Qué permite demostrar |
| --- | --- |
| 1. Catálogo e inventario | Consultar códigos, precios en soles, pasillos, existencias por ubicación y recomendaciones. |
| 2. Precios de menor a mayor | Ordenar una copia por precio con Merge Sort. Agua aparece primero y Aceite al final. |
| 3. Buscar por categoría | Explorar la jerarquía. `Alimentos` incluye los siete productos de Abarrotes, Lácteos y Snacks. |
| 4. Mapa y ruta mínima | Elegir zonas o códigos de producto como origen y destino. De `Entrada` a `P003` se pasa por Abarrotes hasta Lácteos. |
| 5. Clientes y carritos | Registrar con `N` o abrir por código. Agregar, quitar, deshacer, pasar a caja, cancelar o consultar el comprobante de un cliente atendido. |
| 6. Ver cola de caja | Ver a los clientes en orden de llegada. |
| 7. Atender al siguiente | Validar la compra completa y emitir un comprobante o explicar qué producto falta. |
| 8. Reponer estantería | Trasladar manualmente unidades desde almacén y ver la nueva recomendación. |
| 0. Salir | Finalizar la sesión. En el carrito, `0` vuelve al menú sin perder los cambios. |

## Demostración de una compra sin descuentos parciales

Comienza con una sesión nueva. Cada flecha indica que debes pulsar Enter antes de escribir el siguiente valor.

| Paso | Entradas | Resultado esperado |
| --- | --- | --- |
| 1 | `5 → N → Ana → 1 → P003 → 3 → 4` | Ana, C001, pide tres leches y pasa a caja. |
| 2 | `5 → N → Luis → 1 → P003 → 4 → 1 → P001 → 2 → 4` | Luis, C002, pide cuatro leches y dos arroces. Hay cinco leches en estantería. |
| 3 | `6 → 7` | Ana sale primero. El total es S/ 12.60 y quedan dos leches. |
| 4 | `7 → 1` | Se rechaza la compra de Luis. Quedan 20 arroces y 2 leches. El almacén sigue con 20 leches. |
| 5 | `5 → C002 → 2 → P003 → 3 → 0` | Quitar la leche y deshacer recupera las cuatro unidades. El carrito avisa que faltan existencias. |
| 6 | `8 → P003 → 2` | Se trasladan dos leches del almacén. Ahora hay 4 en estantería y 18 en almacén. |
| 7 | `5 → C002 → 4 → 7 → 1` | Luis vuelve a la cola y compra por S/ 25.80. Quedan 18 arroces y 0 leches en estantería. El árbol indica «Reposición urgente». |

## Reglas de integración

[Supermercado](src/smartmarket/Supermercado.java) coordina los módulos. Cada cliente tiene un código único, un carrito y su propia pila de acciones. La aplicación registra los precios y totales en céntimos enteros.

- **COMPRANDO** permite editar, deshacer o cancelar. Agregar comprueba la cantidad acumulada contra la estantería. Deshacer puede recuperar una cantidad que ya no esté disponible y la consola avisa del faltante.
- **EN_COLA** exige un carrito con productos. La cola rechaza duplicados y la integración impide editar o cancelar mientras se espera. Pasar a caja no reserva unidades.
- **Atención** extrae el primer cliente y recorre una copia de sus artículos antes de descontar. Si algo falta, vuelve a `COMPRANDO` con su carrito e historial intactos. Puede corregir la compra y volver al final de la cola.
- **ATENDIDO** se alcanza tras validar y descontar la compra completa. Se conserva una [Compra](src/smartmarket/modelo/Compra.java) inmutable con detalle, subtotales y total. Se limpian carrito e historial para evitar otra venta del mismo pedido.
- **CANCELADO** cierra la compra sin emitir comprobante ni afectar las existencias.

La validación en dos pasadas supone una caja secuencial, un nodo por código y una fila de inventario por producto. Solo se vende desde estantería. La reposición requiere una cantidad positiva que no exceda la reserva de almacén.

## Estructuras y complejidad

Se usan `n` productos, `k` artículos distintos en un carrito, `q` clientes en cola, `c` categorías, `V` zonas y `E` conexiones. Los tiempos corresponden al peor caso, con acceso promedio constante a mapas y conjuntos.

| Estructura | Decisión y funcionamiento | Tiempo |
| --- | --- | --- |
| [Vector de productos](src/smartmarket/inventario/Catalogo.java) | Un arreglo basta para un catálogo de tamaño fijo. Se busca por código y se entrega una copia para las consultas. | O(n) al buscar o copiar |
| [Matriz de inventario](src/smartmarket/inventario/Inventario.java) | Cada fila tiene dos columnas, estantería y almacén. El índice viaja con el producto aunque cambie su posición al ordenar. | O(1) por índice, O(n) al mostrar las dos columnas |
| [Lista enlazada simple](src/smartmarket/carrito/Carrito.java) | Permite tamaños variables. Se recorre por código para acumular unidades o retirar un nodo. Solo hace falta avanzar en una dirección. | O(k) al buscar, agregar, quitar o totalizar. Agregar por código incluye O(n) de catálogo. |
| [Pila LIFO](src/smartmarket/carrito/PilaAcciones.java) | El cambio más reciente se revierte primero. Cada acción conserva la cantidad anterior y la nueva. | O(1) al apilar o desapilar, O(k) al restaurar el nodo |
| [Cola FIFO](src/smartmarket/atencion/ColaClientes.java) | El primero en llegar se atiende primero. Hay referencias al frente y al final. | O(q) al encolar por la verificación de duplicados, O(1) al consultar o retirar el frente |
| [Búsqueda recursiva](src/smartmarket/algoritmos/BuscadorRecursivo.java) | Se detiene al hallar la categoría o recibir un nodo nulo. Si no coincide, visita cada hijo. Reúne los nombres del subárbol y filtra el catálogo una vez. | O(c) para buscar y O(c + n) para filtrar |
| [Merge Sort](src/smartmarket/algoritmos/OrdenadorProductos.java) | Un arreglo de cero o un elemento ya está ordenado. Se ordenan recursivamente las dos mitades y se mezclan por precio, conservando el orden de los empates. | O(n log n) y O(n) de memoria auxiliar máxima |
| [Grafo](src/smartmarket/navegacion/GrafoSupermercado.java) y [BFS](src/smartmarket/navegacion/BuscadorRutas.java) | Listas de adyacencia para pasillos bidireccionales. BFS visita por niveles y reconstruye la ruta con predecesores. Minimiza conexiones, sin estimar distancias físicas. | O(V + E) para BFS, más O(n) para resolver códigos |
| [Árbol de decisión](src/smartmarket/decision/ArbolDecision.java) | Evalúa condiciones binarias hasta llegar a una recomendación. Es IA básica basada en reglas explícitas. | O(h) para altura h, constante en este árbol fijo |
| [Caja](src/smartmarket/Supermercado.java) | Validación, detalle, descuentos y recomendaciones recorren los artículos y acceden a la matriz por índice. | O(k) en tiempo y espacio auxiliar |

El árbol utiliza las cantidades actuales y ofrece estas cinco respuestas.

| Estantería | Con unidades en almacén | Sin unidades en almacén |
| --- | --- | --- |
| Más de 5 | Stock suficiente | Stock suficiente |
| De 1 a 5 | Reponer pronto | Solicitar al proveedor |
| 0 | Reposición urgente | Compra urgente al proveedor |

## Participación comprobable

La distribución de módulos procede del README inicial del equipo. Los cambios y las fusiones se pueden verificar con `git log --oneline --graph --all` y `git show <hash>`.

| Integrante | Aportes registrados | Commits y PR fusionado |
| --- | --- | --- |
| Joseph Gianmarco Soberon Leon | Base compartida, datos, cuatro pruebas individuales iniciales, carrito y pila de acciones | `513cf27`, `1288392`, `663abbf` · PR #1 |
| Claudio Garcia Perez | Catálogo, inventario y Merge Sort | `a3f1274` · PR #3 |
| Percy Daniel Perez Rojas | Búsqueda recursiva, grafo y rutas BFS | `c18be81`, `ea55226`, `0e7b9e5` · PR #2 |
| Gustavo Aarón Cruz Mírez | Cola de clientes, árbol de decisión y [documentación del módulo](docs/aportes/GUSTAVO.md) | `cf71e4c`, `5bd3164` · PR #4 |

La integración de consola y caja y la nueva prueba se prepararon localmente en `feat/integracion`. La tabla refleja los aportes anteriores a esa integración.

## Matriz de participación grupal

| Integrante | Desarrollo | Exposición |
|---|---|---|
| Joseph Gianmarco Soberon Leon | ✅ Sí | ✅ Sí |
| Claudio Garcia Perez | ✅ Sí | ✅ Sí |
| Percy Daniel Perez Rojas | ✅ Sí | ❌ No |
| Gustavo Aarón Cruz Mírez | ✅ Sí | ✅ Sí |

## Verificación y evidencias

Compilación y ejecución local con JDK 21.0.12.1 y `--release 21`. Las cuatro pruebas originales pasaron antes y después de la integración. Cada comprobación fallida detiene la clase con `AssertionError`.

| Prueba | Cobertura | Comprobaciones superadas |
| --- | --- | ---: |
| [PruebaInventario](pruebas/smartmarket/PruebaInventario.java) | Catálogo, ventas, reposición y orden ascendente | 19 |
| [PruebaCarrito](pruebas/smartmarket/PruebaCarrito.java) | Acumulación, total, eliminación, historial y limpieza | 12 |
| [PruebaAtencion](pruebas/smartmarket/PruebaAtencion.java) | Cola, duplicados y las cinco recomendaciones | 10 |
| [PruebaNavegacion](pruebas/smartmarket/PruebaNavegacion.java) | Categorías, descendientes, rutas mínimas y destinos inválidos | 7 |
| [PruebaIntegracion](pruebas/smartmarket/PruebaIntegracion.java) | Compras, rechazo completo, estados, FIFO con reintento, historial, comprobantes, inventario y consultas | 38 |

La prueba integrada produjo estas líneas al procesar el rechazo y el reintento.

```text
OK: la compra rechazada no descuenta ni el arroz ni la leche
OK: Luis recupera su carrito y Eva mantiene su turno
OK: el rechazo conserva el historial
OK: deshacer restaura la cantidad y advierte que ya no hay stock suficiente
OK: reposición inválida sin cambios
OK: reponer dos leches resuelve el faltante
OK: Luis reingresa al final de la cola
OK: Eva es atendida antes del reintento
OK: reintento exitoso por 2580 céntimos
```

## Entrega académica

La consigna `EI_Evaluacion_Final_30710.pdf` se consultó en una copia local fuera del repositorio. El NRC 30710 coincide con el README original y el nombre del PDF. Conviene confirmarlo con el equipo porque el nombre del repositorio incluye 4682.

- **Video de exposición en YouTube**. Falta incorporar el enlace real de la exposición con las cámaras encendidas.
- **Seguimiento y sustentación**. Las evidencias de avances en clase y la exposición oral requieren confirmación del equipo.
- **Publicación de la integración**. La entrega final en GitHub queda pendiente de revisión y autorización del equipo.
