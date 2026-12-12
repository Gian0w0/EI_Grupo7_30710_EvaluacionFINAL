package smartmarket.modelo;

public final class Producto {
    private final String codigo, nombre, categoria, ubicacion;
    private final int precioCentimos, indiceInventario;
    public Producto(String codigo, String nombre, int precioCentimos, String categoria, String ubicacion, int indiceInventario) {
        this.codigo=codigo; this.nombre=nombre; this.precioCentimos=precioCentimos;
        this.categoria=categoria; this.ubicacion=ubicacion; this.indiceInventario=indiceInventario;
    }
    public String getCodigo(){return codigo;}
    public String getNombre(){return nombre;}
    public int getPrecioCentimos(){return precioCentimos;}
    public String getCategoria(){return categoria;}
    public String getUbicacion(){return ubicacion;}
    public int getIndiceInventario(){return indiceInventario;}
}
