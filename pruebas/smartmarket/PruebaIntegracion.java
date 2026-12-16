package smartmarket;

import java.util.List;

import static smartmarket.modelo.Cliente.EstadoCliente.*;

public class PruebaIntegracion {
    private static void check(boolean ok, String mensaje) {
        if (!ok) throw new AssertionError(mensaje);
        System.out.println("OK: " + mensaje);
    }

    public static void main(String[] args) {
        catalogoYRutas();
        carritoYCancelacion();
        compraYReintento();
        System.out.println("Pruebas de integración completadas");
    }

    private static void catalogoYRutas() {
        var s = new Supermercado();
        var ordenados = s.productosPorPrecio();
        check(ordenados.length == 10 && ordenados[0].getCodigo().equals("P007")
                && ordenados[0].getIndiceInventario() == 6, "Merge Sort conserva el índice de Agua");
        for (int i = 1; i < ordenados.length; i++) {
            if (ordenados[i - 1].getPrecioCentimos() > ordenados[i].getPrecioCentimos()) {
                throw new AssertionError("Precios fuera de orden en la posición " + i);
            }
        }
        check(s.productos()[0].getCodigo().equals("P001") && s.estanteria("P001") == 20
                && s.estanteria("P007") == 25, "ordenar conserva el catálogo y las existencias");
        check(s.buscarPorCategoria("Alimentos").length == 7
                && s.buscarPorCategoria("Lácteos").length == 2
                && s.buscarPorCategoria("Inexistente").length == 0, "búsqueda recursiva por categoría");
        check(s.ruta("Entrada", "P003").equals(List.of("Entrada", "Abarrotes", "Lácteos")),
                "BFS encuentra la ruta mínima hasta la leche");
        check(s.ruta("P003", "Caja").equals(List.of("Lácteos", "Limpieza", "Caja")),
                "ruta desde el pasillo de un producto hasta la caja");
        check(s.ruta("P003", "P006").equals(List.of("Lácteos"))
                && s.ruta("Entrada", "P999").isEmpty(), "misma zona y destino desconocido");
    }

    private static void carritoYCancelacion() {
        var s = new Supermercado();
        check(s.registrarCliente("   ") == null, "rechaza nombres vacíos");
        String ana = s.registrarCliente("Ana");
        String luis = s.registrarCliente("Luis");
        check(s.estadoCliente("C999") == null && !s.encolar("C999") && !s.cancelar("C999")
                && !s.agregarProducto("C999", "P003", 1), "rechaza operaciones de clientes desconocidos");
        check(s.estadoCliente(ana) == COMPRANDO && !s.encolar(ana), "carrito vacío fuera de caja");
        check(!s.agregarProducto(ana, "P999", 1) && !s.agregarProducto(ana, "P003", 0)
                && !s.agregarProducto(ana, "P003", -1), "rechaza códigos y cantidades inválidos");
        check(s.agregarProducto(ana, "P003", 2) && s.agregarProducto(ana, "P003", 3)
                && s.totalCarrito(ana) == 2100, "acumula unidades hasta el límite de estantería");
        check(!s.agregarProducto(ana, "P003", 1) && !s.agregarProducto(ana, "P003", Integer.MAX_VALUE)
                && s.totalCarrito(ana) == 2100, "rechaza excesos y desbordamientos sin alterar el total");
        check(s.agregarProducto(luis, "P001", 1) && s.deshacer(ana)
                && s.totalCarrito(ana) == 840 && s.totalCarrito(luis) == 450, "historial LIFO por cliente");
        check(s.eliminarProducto(ana, "P003") && s.totalCarrito(ana) == 0
                && s.deshacer(ana) && s.totalCarrito(ana) == 840, "deshacer recupera el producto eliminado");
        check(s.cancelar(ana) && s.estadoCliente(ana) == CANCELADO
                && !s.encolar(ana) && !s.deshacer(ana) && !s.agregarProducto(ana, "P001", 1),
                "la cancelación cierra el carrito");
        check(s.comprobante(ana) == null && s.estanteria("P003") == 5, "cancelar no genera una venta");
    }

    private static void compraYReintento() {
        var s = new Supermercado();
        String ana = s.registrarCliente("Ana");
        String luis = s.registrarCliente("Luis");
        String eva = s.registrarCliente("Eva");
        check(s.atenderSiguiente().compra() == null, "atención sin clientes");
        check(s.agregarProducto(ana, "P003", 3) && s.encolar(ana), "Ana pide tres leches");
        check(s.estadoCliente(ana) == EN_COLA && !s.encolar(ana) && !s.cancelar(ana)
                && !s.agregarProducto(ana, "P001", 1) && !s.eliminarProducto(ana, "P003")
                && !s.deshacer(ana), "en cola se bloquean duplicados y cambios");

        // La lista inserta al inicio. El arroz se revisará antes que la leche insuficiente.
        check(s.agregarProducto(luis, "P003", 4) && s.agregarProducto(luis, "P001", 2)
                && s.encolar(luis), "Luis pide cuatro leches y dos arroces");
        check(s.agregarProducto(eva, "P007", 1) && s.encolar(eva)
                && ana.equals(s.siguienteEnCaja()) && s.estanteria("P003") == 5,
                "encolar respeta el turno y aún no descuenta existencias");

        var primera = s.atenderSiguiente().compra();
        check(primera != null && ana.equals(primera.getCodigoCliente()) && primera.getTotalCentimos() == 1260
                && s.estadoCliente(ana) == ATENDIDO && luis.equals(s.siguienteEnCaja()), "venta FIFO de Ana");
        check(s.estanteria("P003") == 2 && s.almacen("P003") == 20
                && s.recomendacion("P003").equals("Reponer pronto"), "venta solo desde estantería");
        check(s.totalCarrito(ana) == 0 && !s.encolar(ana)
                && !s.agregarProducto(ana, "P003", 1) && !s.eliminarProducto(ana, "P003")
                && !s.deshacer(ana) && !s.cancelar(ana), "una compra atendida no se modifica ni se repite");

        var rechazo = s.atenderSiguiente();
        check(rechazo.compra() == null && rechazo.mensaje().contains("P003") && s.comprobante(luis) == null,
                "la falta de leche impide emitir el comprobante");
        check(s.estanteria("P001") == 20 && s.estanteria("P003") == 2 && s.almacen("P003") == 20,
                "la compra rechazada no descuenta ni el arroz ni la leche");
        check(s.estadoCliente(luis) == COMPRANDO && eva.equals(s.siguienteEnCaja())
                && s.totalCarrito(luis) == 2580, "Luis recupera su carrito y Eva mantiene su turno");
        check(s.deshacer(luis) && s.totalCarrito(luis) == 1680, "el rechazo conserva el historial");

        check(s.eliminarProducto(luis, "P003") && s.advertenciaStock(luis).isEmpty()
                && s.deshacer(luis) && s.advertenciaStock(luis).contains("P003")
                && s.totalCarrito(luis) == 1680 && s.estanteria("P003") == 2,
                "deshacer restaura la cantidad y advierte que ya no hay stock suficiente");

        check(!s.reponer("P003", 21) && !s.reponer("P003", 0) && s.estanteria("P003") == 2
                && s.almacen("P003") == 20, "reposición inválida sin cambios");
        check(s.reponer("P003", 2) && s.estanteria("P003") == 4 && s.almacen("P003") == 18
                && s.advertenciaStock(luis).isEmpty(), "reponer dos leches resuelve el faltante");
        check(s.agregarProducto(luis, "P001", 2) && s.encolar(luis)
                && eva.equals(s.siguienteEnCaja()), "Luis reingresa al final de la cola");
        var segunda = s.atenderSiguiente().compra();
        check(segunda != null && eva.equals(segunda.getCodigoCliente())
                && luis.equals(s.siguienteEnCaja()), "Eva es atendida antes del reintento");

        var venta = s.atenderSiguiente().compra();
        check(venta != null && luis.equals(venta.getCodigoCliente()) && venta.getTotalCentimos() == 2580
                && s.estadoCliente(luis) == ATENDIDO, "reintento exitoso por 2580 céntimos");
        check(venta.getDetalle().contains("P001") && venta.getDetalle().contains("Arroz")
                && venta.getDetalle().contains("P003") && venta.getDetalle().contains("Leche"),
                "comprobante con códigos y nombres de ambos productos");
        check(!primera.getCodigo().equals(venta.getCodigo())
                && s.comprobante(ana).getCodigo().equals(primera.getCodigo())
                && s.comprobante(luis).getCodigo().equals(venta.getCodigo()), "comprobantes distintos y consultables");
        check(s.siguienteEnCaja() == null && s.atenderSiguiente().compra() == null
                && s.estanteria("P001") == 18 && s.estanteria("P003") == 0
                && s.almacen("P003") == 18, "cada venta se descuenta una sola vez");
        check(s.recomendacion("P003").equals("Reposición urgente")
                && s.recomendacion("P001").equals("Stock suficiente"), "el árbol consulta el inventario final");
    }
}
