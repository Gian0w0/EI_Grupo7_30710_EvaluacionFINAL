# Aporte de Gustavo Aarón Cruz Mírez

**Módulo:** Cola FIFO y Árbol de Decisión  
**Actividades:** 4 (FIFO) y 7  
**Rama:** `feat/caja-decisiones`

## Estructuras implementadas

### 1. ColaClientes (Cola FIFO)
- Implementada como lista enlazada propia (nodos internos con frente y fin).
- No se usaron las clases `Queue` ni `Deque` de Java.
- Métodos:
  - `enqueue`: solo acepta clientes en estado `COMPRANDO`, los cambia a `EN_COLA` y rechaza duplicados.
  - `dequeue`: retira el cliente del frente (no cambia el estado a `ATENDIDO`).
  - `peek`, `isEmpty` y `mostrarCola`.
- Complejidad de las operaciones principales: O(1) en el mejor caso, O(n) al verificar duplicados.

### 2. Árbol de Decisión (IA básica)
- Estructura de árbol binario con nodos de condición y hojas de recomendación.
- Condiciones utilizadas: `ESTANTERIA_MAYOR_5`, `ESTANTERIA_CERO`, `ALMACEN_MAYOR_0`.
- El método `evaluar(int estanteria, int almacen)` recorre el árbol y retorna una de las 5 recomendaciones exactas:
  - Stock suficiente
  - Reposición urgente
  - Compra urgente al proveedor
  - Reponer pronto
  - Solicitar al proveedor
- Se lanza `IllegalArgumentException` si las cantidades son negativas.
- **No es Machine Learning**: es un sistema de reglas explícitas (árbol de decisión clásico).

## Pruebas
Se ejecutó `PruebaAtencion.java` y todas las comprobaciones pasaron correctamente (orden FIFO, rechazo de duplicados, las 5 recomendaciones y casos límite).

## Limitaciones
- La cola verifica duplicados recorriendo toda la lista (O(n)).
- El árbol está construido de forma estática en el constructor.