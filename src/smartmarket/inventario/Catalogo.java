package smartmarket.inventario;
import smartmarket.modelo.Producto;
public class Catalogo {
    private final Producto[] productos;
    public Catalogo(Producto[] productos){this.productos=productos.clone();}
    public Producto buscarPorCodigo(String codigo) { throw new UnsupportedOperationException("TODO: buscarPorCodigo"); }
    public String mostrarCatalogo() { throw new UnsupportedOperationException("TODO: mostrarCatalogo"); }
    public Producto[] obtenerCopia() { throw new UnsupportedOperationException("TODO: obtenerCopia"); }
}
