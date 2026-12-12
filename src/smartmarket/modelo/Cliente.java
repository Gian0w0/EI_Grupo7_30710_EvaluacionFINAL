package smartmarket.modelo;
import smartmarket.carrito.Carrito;
public class Cliente {
    public enum EstadoCliente { COMPRANDO, EN_COLA, ATENDIDO, CANCELADO }
    private final String codigo, nombre;
    private final Carrito carrito = new Carrito();
    private EstadoCliente estado = EstadoCliente.COMPRANDO;
    public Cliente(String codigo, String nombre){this.codigo=codigo;this.nombre=nombre;}
    public String getCodigo(){return codigo;}
    public String getNombre(){return nombre;}
    public Carrito getCarrito(){return carrito;}
    public EstadoCliente getEstado(){return estado;}
    public void setEstado(EstadoCliente estado){this.estado=estado;}
}
