package smartmarket.inventario;

public class Inventario {
    private final int[][] stock;
    public Inventario(int[][] inicial){stock=new int[inicial.length][];for(int i=0;i<inicial.length;i++)stock[i]=inicial[i].clone();}
    public int consultarEstanteria(int indice) { throw new UnsupportedOperationException("TODO: consultarEstanteria"); }
    public int consultarAlmacen(int indice) { throw new UnsupportedOperationException("TODO: consultarAlmacen"); }
    public boolean hayStock(int indice, int cantidad) { throw new UnsupportedOperationException("TODO: hayStock"); }
    public boolean descontarStock(int indice, int cantidad) { throw new UnsupportedOperationException("TODO: descontarStock"); }
    public boolean reponerEstanteria(int indice, int cantidad) { throw new UnsupportedOperationException("TODO: reponerEstanteria"); }
    public String mostrarInventario() { throw new UnsupportedOperationException("TODO: mostrarInventario"); }
}
