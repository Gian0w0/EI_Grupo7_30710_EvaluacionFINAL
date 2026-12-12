package smartmarket;
import smartmarket.atencion.*;
import smartmarket.decision.*;
import smartmarket.modelo.Cliente;
public class PruebaAtencion {
    private static void check(boolean ok,String mensaje){if(!ok)throw new AssertionError(mensaje);System.out.println("OK: "+mensaje);}
    public static void main(String[] args){
        var q=new ColaClientes();var a=new Cliente("C001","Ana");var b=new Cliente("C002","Luis");
        check(q.isEmpty(),"cola vacía");
        check(q.enqueue(a)&&q.enqueue(b),"encolar dos clientes");
        check(!q.enqueue(a),"rechazar duplicado");
        check(q.peek()==a&&q.dequeue()==a&&q.dequeue()==b,"orden FIFO");
        check(q.dequeue()==null&&q.isEmpty(),"cola vacía después de atender");
        var arbol=new ArbolDecision();
        check(arbol.evaluar(6,0).equals("Stock suficiente"),"stock normal");
        check(arbol.evaluar(0,1).equals("Reposición urgente"),"reposición urgente");
        check(arbol.evaluar(0,0).equals("Compra urgente al proveedor"),"proveedor urgente");
        check(arbol.evaluar(5,1).equals("Reponer pronto"),"reponer pronto");
        check(arbol.evaluar(5,0).equals("Solicitar al proveedor"),"solicitar proveedor");
        System.out.println("Pruebas completadas");
    }
}
