package smartmarket.carrito;

import smartmarket.modelo.Producto;

import java.util.List;
import java.util.ArrayList;

public class Carrito {
    private NodoCarrito cabeza;
    private final PilaAcciones historial = new PilaAcciones();

    public boolean agregarProducto(Producto producto, int cantidad) {

        if (producto == null || cantidad <= 0) {
            return false;
        }

        NodoCarrito existente = buscarProducto(producto.getCodigo());

        if (existente != null) {
            int anterior = existente.cantidad;
            existente.cantidad += cantidad;

            historial.push(new AccionCarrito(producto, anterior, existente.cantidad));
        } else {
            NodoCarrito nuevo = new NodoCarrito(producto, cantidad);

            nuevo.siguiente = cabeza;
            cabeza = nuevo;

            historial.push(new AccionCarrito(producto, 0, cantidad));
        }

        return true;
    }

    public boolean eliminarProducto(String codigo) {
        NodoCarrito actual = cabeza;
        NodoCarrito anterior = null;

        while (actual != null) {
            if (actual.producto.getCodigo().equals(codigo)) {

                historial.push(new AccionCarrito(actual.producto, actual.cantidad, 0));

                if (anterior == null) {
                    cabeza = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }

                return true;
            }

            anterior = actual;
            actual = actual.siguiente;
        }

        return false;
    }

    public NodoCarrito buscarProducto(String codigo) {
        NodoCarrito actual = cabeza;

        while (actual != null) {
            if (actual.producto.getCodigo().equals(codigo)) {
                return actual;
            }

            actual = actual.siguiente;
        }

        return null;
    }


    public String mostrarCarrito() {
        if (estaVacio()) {
            return "El carrito está vacío.";
        }

        StringBuilder resultado = new StringBuilder();
        NodoCarrito actual = cabeza;

        resultado.append("--- CARRITO DE COMPRAS ---\n");

        while (actual != null) {
            resultado.append(actual.producto.getCodigo()).append(" - ").append(actual.producto.getNombre()).append(" | Cantidad: ").append(actual.cantidad).append("\n");

            actual = actual.siguiente;
        }

        resultado.append(String.format("Total: S/ %.2f", calcularTotal() / 100.0));

        return resultado.toString();
    }


    public int calcularTotal() {
        int total = 0;
        NodoCarrito actual = cabeza;

        while (actual != null) {

            total += actual.producto.getPrecioCentimos() * actual.cantidad;

            actual = actual.siguiente;
        }

        return total;
    }


    public boolean deshacerAccion() {
        if (historial.isEmpty()) {
            return false;
        }

        AccionCarrito accion = historial.pop();

        Producto producto = accion.getProducto();
        int cantidadAnterior = accion.getCantidadAnterior();

        NodoCarrito actual = cabeza;
        NodoCarrito anterior = null;

        while (actual != null && !actual.producto.getCodigo().equals(producto.getCodigo())) {

            anterior = actual;
            actual = actual.siguiente;
        }

        if (cantidadAnterior == 0) {

            // Eliminar el producto agregado
            if (actual != null) {
                if (anterior == null) {
                    cabeza = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
            }

        } else if (actual != null) {

            // Restaurar la cantidad anterior
            actual.cantidad = cantidadAnterior;

        } else {

            // Recuperar un producto eliminado
            NodoCarrito nuevo = new NodoCarrito(producto, cantidadAnterior);

            nuevo.siguiente = cabeza;
            cabeza = nuevo;
        }

        return true;
    }

    public boolean estaVacio() {
        return cabeza == null;
    }

    public void limpiar() {
        cabeza = null;
        historial.clear();
    }

    public List<NodoCarrito> obtenerItems() {
        List<NodoCarrito> items = new ArrayList<>();

        NodoCarrito actual = cabeza;

        while (actual != null) {
            items.add(new NodoCarrito(actual.producto, actual.cantidad));

            actual = actual.siguiente;
        }

        return items;
    }

}
