package smartmarket.carrito;
import smartmarket.modelo.Producto;
public class NodoCarrito {
    final Producto producto;
    int cantidad;
    NodoCarrito siguiente;
    public NodoCarrito(Producto producto,int cantidad){this.producto=producto;this.cantidad=cantidad;}
    public Producto getProducto(){return producto;}
    public int getCantidad(){return cantidad;}
}
