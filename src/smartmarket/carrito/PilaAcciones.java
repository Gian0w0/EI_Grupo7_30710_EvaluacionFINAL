package smartmarket.carrito;

public class PilaAcciones {

    // Nodo interno de la pila
    private static class Nodo {
        AccionCarrito accion;
        Nodo siguiente;

        Nodo(AccionCarrito accion) {
            this.accion = accion;
            this.siguiente = null;
        }
    }

    // Referencia al elemento superior
    private Nodo tope;

    // Agregar una acción a la pila
    public void push(AccionCarrito accion) {
        Nodo nuevo = new Nodo(accion);
        nuevo.siguiente = tope;
        tope = nuevo;
    }

    // Retirar la última acción
    public AccionCarrito pop() {
        if (isEmpty()) {
            return null;
        }

        AccionCarrito accion = tope.accion;
        tope = tope.siguiente;

        return accion;
    }

    // Consultar la última acción sin retirarla
    public AccionCarrito peek() {
        if (isEmpty()) {
            return null;
        }

        return tope.accion;
    }

    // Comprobar si la pila está vacía
    public boolean isEmpty() {
        return tope == null;
    }

    // Vaciar el historial de acciones
    public void clear() {
        tope = null;
    }
}
