package smartmarket;

import smartmarket.algoritmos.BuscadorRecursivo;
import smartmarket.algoritmos.OrdenadorProductos;
import smartmarket.atencion.ColaClientes;
import smartmarket.carrito.Carrito;
import smartmarket.carrito.NodoCarrito;
import smartmarket.decision.ArbolDecision;
import smartmarket.inventario.Catalogo;
import smartmarket.inventario.Inventario;
import smartmarket.modelo.Categoria;
import smartmarket.modelo.Cliente;
import smartmarket.modelo.Cliente.EstadoCliente;
import smartmarket.modelo.Compra;
import smartmarket.modelo.Producto;
import smartmarket.navegacion.BuscadorRutas;
import smartmarket.navegacion.GrafoSupermercado;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Una sesión en memoria, con una sola caja y un carrito privado por cliente. */
public class Supermercado {
    private final Catalogo catalogo = new Catalogo(DatosPrueba.productos());
    private final Inventario inventario = new Inventario(DatosPrueba.inventario());
    private final Categoria raiz = DatosPrueba.categorias();
    private final BuscadorRecursivo buscador = new BuscadorRecursivo();
    private final GrafoSupermercado mapa = new GrafoSupermercado();
    private final ArbolDecision arbol = new ArbolDecision();
    private final ColaClientes cola = new ColaClientes();
    private final Map<String, Cliente> clientes = new LinkedHashMap<>();
    private final Map<String, Compra> comprobantes = new LinkedHashMap<>();

    public Supermercado() {
        String[] zonas = DatosPrueba.zonas();
        for (String zona : zonas) {
            mapa.agregarZona(zona);
        }
        for (int[] conexion : DatosPrueba.conexiones()) {
            mapa.agregarConexion(zonas[conexion[0]], zonas[conexion[1]]);
        }
    }

    public Producto[] productos() {
        return catalogo.obtenerCopia();
    }

    public Producto buscarProducto(String codigo) {
        return catalogo.buscarPorCodigo(codigo);
    }

    public Producto[] productosPorPrecio() {
        return new OrdenadorProductos().mergeSort(productos());
    }

    public String mostrarCategorias() {
        return buscador.mostrarJerarquia(raiz, 0);
    }

    public Producto[] buscarPorCategoria(String nombre) {
        return buscador.buscarProductosPorCategoria(raiz, nombre, productos());
    }

    public String mostrarMapa() {
        return mapa.mostrarMapa();
    }

    // Tanto el origen como el destino pueden ser una zona o un código de producto.
    public List<String> ruta(String origen, String destino) {
        return new BuscadorRutas().buscarRuta(mapa, zonaDe(origen), zonaDe(destino));
    }

    private String zonaDe(String referencia) {
        Producto producto = buscarProducto(referencia);
        return producto == null ? referencia : producto.getUbicacion();
    }

    public int estanteria(String codigo) {
        Producto producto = buscarProducto(codigo);
        return producto == null ? -1 : inventario.consultarEstanteria(producto.getIndiceInventario());
    }

    public int almacen(String codigo) {
        Producto producto = buscarProducto(codigo);
        return producto == null ? -1 : inventario.consultarAlmacen(producto.getIndiceInventario());
    }

    public String recomendacion(String codigo) {
        Producto producto = buscarProducto(codigo);
        return producto == null ? null : evaluarReposicion(producto.getIndiceInventario());
    }

    private String evaluarReposicion(int indice) {
        return arbol.evaluar(inventario.consultarEstanteria(indice), inventario.consultarAlmacen(indice));
    }

    public boolean reponer(String codigo, int cantidad) {
        Producto producto = buscarProducto(codigo);
        return producto != null && inventario.reponerEstanteria(producto.getIndiceInventario(), cantidad);
    }

    public String mostrarProductos(Producto[] productos) {
        String formato = "%-7s %-11s %5s  %-10s %10s %8s  %s%n";
        StringBuilder tabla = new StringBuilder(String.format(formato,
                "Código", "Producto", "S/", "Pasillo", "Estantería", "Almacén", "Recomendación"));
        for (Producto p : productos) {
            int indice = p.getIndiceInventario();
            int estante = inventario.consultarEstanteria(indice);
            int reserva = inventario.consultarAlmacen(indice);
            String precio = String.format(Locale.ROOT, "%.2f", p.getPrecioCentimos() / 100.0);
            tabla.append(String.format(formato, p.getCodigo(), p.getNombre(), precio, p.getUbicacion(),
                    estante, reserva, arbol.evaluar(estante, reserva)));
        }
        return tabla.toString();
    }

    public String registrarCliente(String nombre) {
        if (nombre == null || nombre.isBlank()) return null;

        String codigo = String.format(Locale.ROOT, "C%03d", clientes.size() + 1);
        clientes.put(codigo, new Cliente(codigo, nombre.strip()));
        return codigo;
    }

    public EstadoCliente estadoCliente(String codigo) {
        Cliente cliente = clientes.get(codigo);
        return cliente == null ? null : cliente.getEstado();
    }

    public String mostrarClientes() {
        StringBuilder lista = new StringBuilder();
        for (Cliente cliente : clientes.values()) {
            lista.append(cliente.getCodigo()).append(" - ").append(cliente.getNombre())
                    .append(" | ").append(cliente.getEstado()).append('\n');
        }
        return lista.toString();
    }

    public String mostrarCarrito(String codigo) {
        Cliente cliente = clientes.get(codigo);
        return cliente == null ? "Cliente desconocido." : cliente.getCarrito().mostrarCarrito();
    }

    public int totalCarrito(String codigo) {
        Cliente cliente = clientes.get(codigo);
        return cliente == null ? -1 : cliente.getCarrito().calcularTotal();
    }

    private Carrito carritoEditable(String codigo) {
        return estadoCliente(codigo) == EstadoCliente.COMPRANDO ? clientes.get(codigo).getCarrito() : null;
    }

    public boolean agregarProducto(String codigoCliente, String codigoProducto, int cantidad) {
        Carrito carrito = carritoEditable(codigoCliente);
        Producto producto = buscarProducto(codigoProducto);
        if (carrito == null || producto == null || cantidad <= 0) return false;

        NodoCarrito item = carrito.buscarProducto(codigoProducto);
        int acumulado = item == null ? 0 : item.getCantidad();
        int disponible = inventario.consultarEstanteria(producto.getIndiceInventario());
        // Comparar por resta evita desbordar al sumar una cantidad muy grande.
        return cantidad <= disponible - acumulado && carrito.agregarProducto(producto, cantidad);
    }

    public boolean eliminarProducto(String cliente, String producto) {
        Carrito carrito = carritoEditable(cliente);
        return carrito != null && carrito.eliminarProducto(producto);
    }

    public boolean deshacer(String cliente) {
        Carrito carrito = carritoEditable(cliente);
        return carrito != null && carrito.deshacerAccion();
    }

    public boolean cancelar(String codigo) {
        Carrito carrito = carritoEditable(codigo);
        if (carrito == null) return false;

        carrito.limpiar();
        clientes.get(codigo).setEstado(EstadoCliente.CANCELADO);
        return true;
    }

    public boolean encolar(String codigo) {
        Carrito carrito = carritoEditable(codigo);
        return carrito != null && !carrito.estaVacio() && cola.enqueue(clientes.get(codigo));
    }

    public String mostrarCola() {
        return cola.mostrarCola();
    }

    public String siguienteEnCaja() {
        Cliente cliente = cola.peek();
        return cliente == null ? null : cliente.getCodigo();
    }

    public Compra comprobante(String codigoCliente) {
        return comprobantes.get(codigoCliente);
    }

    public String advertenciaStock(String codigoCliente) {
        Cliente cliente = clientes.get(codigoCliente);
        return cliente == null ? "Cliente desconocido." : faltante(cliente.getCarrito().obtenerItems());
    }

    private String faltante(List<NodoCarrito> items) {
        for (NodoCarrito item : items) {
            Producto p = item.getProducto();
            int indice = p.getIndiceInventario();
            if (!inventario.hayStock(indice, item.getCantidad())) {
                return p.getNombre() + " (" + p.getCodigo() + "): se piden " + item.getCantidad()
                        + " y quedan " + inventario.consultarEstanteria(indice) + " en estantería.";
            }
        }
        return "";
    }

    private Compra crearComprobante(String cliente, List<NodoCarrito> items, int total) {
        String numero = String.format(Locale.ROOT, "V%03d", comprobantes.size() + 1);
        StringBuilder detalle = new StringBuilder();
        for (NodoCarrito item : items) {
            Producto p = item.getProducto();
            int subtotal = item.getCantidad() * p.getPrecioCentimos();
            detalle.append(String.format(Locale.ROOT, "%s  %-11s %2d x S/ %.2f   S/ %.2f%n",
                    p.getCodigo(), p.getNombre(), item.getCantidad(),
                    p.getPrecioCentimos() / 100.0, subtotal / 100.0));
        }
        return new Compra(numero, cliente, detalle.toString(), total);
    }

    /** La compra es nula si la cola está vacía o si se rechazó la venta. */
    public record Atencion(Compra compra, String mensaje) {}

    public Atencion atenderSiguiente() {
        Cliente cliente = cola.dequeue();
        if (cliente == null) return new Atencion(null, "La cola está vacía.");

        String codigo = cliente.getCodigo();
        Carrito carrito = cliente.getCarrito();
        List<NodoCarrito> items = carrito.obtenerItems();

        // Encolar no reserva stock. Otra venta pudo agotar un producto.
        String error = items.isEmpty() ? "Carrito vacío." : faltante(items);
        if (!error.isEmpty()) {
            cliente.setEstado(EstadoCliente.COMPRANDO);
            return new Atencion(null, "Compra rechazada para " + codigo + ". " + error
                    + "\nNo se descontó ningún producto. Puedes corregir el carrito y volver a la cola.");
        }

        Compra compra = crearComprobante(codigo, items, carrito.calcularTotal());

        // La caja es secuencial. Cada código ocupa un único nodo y una fila distinta.
        // Se descuenta la misma lista que se validó completa en la primera pasada.
        StringBuilder recomendaciones = new StringBuilder("Después de la venta\n");
        for (NodoCarrito item : items) {
            Producto p = item.getProducto();
            int indice = p.getIndiceInventario();
            inventario.descontarStock(indice, item.getCantidad());
            recomendaciones.append(p.getNombre()).append(" - ").append(evaluarReposicion(indice)).append('\n');
        }
        comprobantes.put(codigo, compra);
        carrito.limpiar();
        cliente.setEstado(EstadoCliente.ATENDIDO);
        return new Atencion(compra, recomendaciones.toString());
    }
}
