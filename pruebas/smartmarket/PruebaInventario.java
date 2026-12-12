package smartmarket;
import smartmarket.inventario.*;
import smartmarket.algoritmos.*;
public class PruebaInventario {
    private static void check(boolean ok,String mensaje){if(!ok)throw new AssertionError(mensaje);System.out.println("OK: "+mensaje);}
    public static void main(String[] args){
        var c=new Catalogo(DatosPrueba.productos());var i=new Inventario(DatosPrueba.inventario());
        check(c.buscarPorCodigo("P003").getIndiceInventario()==2,"buscar leche");
        check(c.buscarPorCodigo("P999")==null,"código inexistente");
        check(i.consultarEstanteria(2)==5,"stock inicial");
        check(!i.descontarStock(2,6),"rechazar stock insuficiente");
        check(i.consultarEstanteria(2)==5,"stock intacto");
        check(i.descontarStock(2,3),"venta");
        check(i.reponerEstanteria(2,4),"reposición");
        check(i.consultarEstanteria(2)==6&&i.consultarAlmacen(2)==16,"traslado correcto");
        var orden=new OrdenadorProductos().mergeSort(c.obtenerCopia());
        check(orden.length==10&&orden[0].getCodigo().equals("P007"),"menor precio");
        for(int j=1;j<orden.length;j++)check(orden[j-1].getPrecioCentimos()<=orden[j].getPrecioCentimos(),"orden ascendente");
        check(c.obtenerCopia()[0].getCodigo().equals("P001"),"catálogo original intacto");
        System.out.println("Pruebas completadas");
    }
}
