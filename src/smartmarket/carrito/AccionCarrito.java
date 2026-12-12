package smartmarket.carrito;
import smartmarket.modelo.Producto;
public final class AccionCarrito {
    private final Producto producto;
    private final int cantidadAnterior, cantidadNueva;
    public AccionCarrito(Producto producto,int cantidadAnterior,int cantidadNueva){this.producto=producto;this.cantidadAnterior=cantidadAnterior;this.cantidadNueva=cantidadNueva;}
    public Producto getProducto(){return producto;}
    public int getCantidadAnterior(){return cantidadAnterior;}
    public int getCantidadNueva(){return cantidadNueva;}
}
