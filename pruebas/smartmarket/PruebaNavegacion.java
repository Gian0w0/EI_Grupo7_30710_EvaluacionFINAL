package smartmarket;
import smartmarket.algoritmos.*;
import smartmarket.navegacion.*;
import java.util.List;
public class PruebaNavegacion {
    private static void check(boolean ok,String mensaje){if(!ok)throw new AssertionError(mensaje);System.out.println("OK: "+mensaje);}
    public static void main(String[] args){
        var raiz=DatosPrueba.categorias();var b=new BuscadorRecursivo();
        check(b.buscarCategoria(raiz,"Lácteos")!=null,"categoría existente");
        check(b.buscarCategoria(raiz,"Inexistente")==null,"categoría inexistente");
        check(b.buscarProductosPorCategoria(raiz,"Alimentos",DatosPrueba.productos()).length==7,"productos de subcategorías");
        var g=new GrafoSupermercado();var z=DatosPrueba.zonas();
        for(String zona:z)g.agregarZona(zona);
        for(int[] e:DatosPrueba.conexiones())g.agregarConexion(z[e[0]],z[e[1]]);
        g.agregarZona("Aislada");var rutas=new BuscadorRutas();
        check(rutas.buscarRuta(g,"Entrada","Lácteos").equals(List.of("Entrada","Abarrotes","Lácteos")),"ruta mínima");
        check(rutas.buscarRuta(g,"Entrada","Aislada").isEmpty(),"sin ruta");
        check(rutas.buscarRuta(g,"Entrada","Entrada").equals(List.of("Entrada")),"mismo origen y destino");
        check(rutas.buscarRuta(g,"Entrada","X").isEmpty(),"destino inválido");
        System.out.println("Pruebas completadas");
    }
}
