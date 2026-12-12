package smartmarket.carrito;
import smartmarket.modelo.Producto;
import java.util.List;
public class Carrito {
    private NodoCarrito cabeza;
    private final PilaAcciones historial = new PilaAcciones();
    public boolean agregarProducto(Producto producto, int cantidad) { throw new UnsupportedOperationException("TODO: agregarProducto"); }
    public boolean eliminarProducto(String codigo) { throw new UnsupportedOperationException("TODO: eliminarProducto"); }
    public NodoCarrito buscarProducto(String codigo) { throw new UnsupportedOperationException("TODO: buscarProducto"); }
    public String mostrarCarrito() { throw new UnsupportedOperationException("TODO: mostrarCarrito"); }
    public int calcularTotal() { throw new UnsupportedOperationException("TODO: calcularTotal"); }
    public boolean deshacerAccion() { throw new UnsupportedOperationException("TODO: deshacerAccion"); }
    public boolean estaVacio() { throw new UnsupportedOperationException("TODO: estaVacio"); }
    public void limpiar() { throw new UnsupportedOperationException("TODO: limpiar"); }
    public List<NodoCarrito> obtenerItems() { throw new UnsupportedOperationException("TODO: obtenerItems"); }
}
