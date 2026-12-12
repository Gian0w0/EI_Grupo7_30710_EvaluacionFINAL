package smartmarket;
import smartmarket.carrito.*;
public class PruebaCarrito {
    private static void check(boolean ok,String mensaje){if(!ok)throw new AssertionError(mensaje);System.out.println("OK: "+mensaje);}
    public static void main(String[] args){
        var p=DatosPrueba.productos(); var c=new Carrito();
        check(c.estaVacio(),"carrito vacío");
        check(c.agregarProducto(p[0],2),"agregar arroz");
        check(c.agregarProducto(p[2],1),"agregar leche");
        check(c.calcularTotal()==1320,"total 13.20");
        check(c.agregarProducto(p[0],1),"incrementar arroz");
        check(c.deshacerAccion(),"deshacer incremento");
        check(c.buscarProducto("P001").getCantidad()==2,"cantidad restaurada");
        check(c.eliminarProducto("P003"),"eliminar leche");
        check(c.deshacerAccion(),"restaurar leche");
        check(c.calcularTotal()==1320,"total restaurado");
        check(!c.agregarProducto(p[0],0),"cantidad inválida");
        c.limpiar(); check(c.estaVacio()&&!c.deshacerAccion(),"limpieza de historial");
        System.out.println("Pruebas completadas");
    }
}
