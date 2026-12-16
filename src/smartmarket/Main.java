package smartmarket;

import smartmarket.modelo.Cliente.EstadoCliente;
import smartmarket.modelo.Compra;
import smartmarket.modelo.Producto;

import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private final Supermercado mercado = new Supermercado();
    private final Scanner entrada = new Scanner(System.in,
            System.console() == null ? StandardCharsets.UTF_8 : System.console().charset());

    public static void main(String[] args) {
        // Mantener el mismo separador decimal en catálogo, carrito y comprobante.
        Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("es-PE"));
        try {
            new Main().ejecutar();
        } catch (NoSuchElementException finDeEntrada) {
            System.out.println("\nFin de la entrada.");
        }
    }

    private void ejecutar() {
        while (true) {
            System.out.println("""

                    ===== SMARTMARKET | Grupo 7 =====
                    1. Catálogo e inventario          5. Clientes y carritos
                    2. Precios de menor a mayor       6. Ver cola de caja
                    3. Buscar por categoría           7. Atender al siguiente
                    4. Mapa y ruta mínima             8. Reponer estantería
                    0. Salir""");
            switch (leer("Opción")) {
                case "1" -> mostrar(mercado.productos());
                case "2" -> mostrar(mercado.productosPorPrecio());
                case "3" -> buscarCategoria();
                case "4" -> buscarRuta();
                case "5" -> elegirCliente();
                case "6" -> System.out.println(mercado.mostrarCola());
                case "7" -> atender();
                case "8" -> reponer();
                case "0" -> {
                    System.out.println("Hasta pronto.");
                    return;
                }
                default -> System.out.println("Elige una opción del 0 al 8.");
            }
        }
    }

    private void mostrar(Producto[] productos) {
        if (productos.length == 0) {
            System.out.println("No se encontraron productos en esa categoría.");
        } else {
            System.out.print(mercado.mostrarProductos(productos));
        }
    }

    private void buscarCategoria() {
        String jerarquia = mercado.mostrarCategorias();
        System.out.print(jerarquia);
        String nombre = leerNombre("Categoría", jerarquia.lines().toList());
        mostrar(mercado.buscarPorCategoria(nombre));
    }

    private void buscarRuta() {
        System.out.print(mercado.mostrarMapa());
        System.out.println("Escribe una zona o un código de producto, por ejemplo Entrada y P003.");
        List<String> zonas = List.of(DatosPrueba.zonas());
        String origen = leerNombre("Origen", zonas);
        String destino = leerNombre("Destino", zonas);
        List<String> ruta = mercado.ruta(origen, destino);
        if (ruta.isEmpty()) {
            System.out.println("No hay ruta. Revisa las zonas y los códigos.");
        } else {
            System.out.println(String.join(" -> ", ruta) + " | Conexiones: " + (ruta.size() - 1));
        }
    }

    private void elegirCliente() {
        System.out.print(mercado.mostrarClientes());
        String codigo = leer("Código de cliente, N para registrar o 0 para volver").toUpperCase(Locale.ROOT);
        if (codigo.equals("0")) return;
        if (codigo.equals("N")) {
            codigo = mercado.registrarCliente(leer("Nombre del cliente"));
            if (codigo == null) {
                System.out.println("El nombre no puede estar vacío.");
                return;
            }
            System.out.println("Cliente registrado con código " + codigo);
        }

        EstadoCliente estado = mercado.estadoCliente(codigo);
        if (estado == null) {
            System.out.println("Cliente desconocido.");
        } else if (estado == EstadoCliente.ATENDIDO) {
            mostrarComprobante(mercado.comprobante(codigo));
        } else if (estado == EstadoCliente.COMPRANDO) {
            editarCarrito(codigo);
        } else if (estado == EstadoCliente.EN_COLA) {
            System.out.println("En cola. El carrito está bloqueado hasta la atención.");
            System.out.println(mercado.mostrarCarrito(codigo));
        } else {
            System.out.println("La compra fue cancelada.");
        }
    }

    private void editarCarrito(String cliente) {
        while (mercado.estadoCliente(cliente) == EstadoCliente.COMPRANDO) {
            System.out.println("\nCliente " + cliente + " | " + mercado.mostrarCarrito(cliente));
            String aviso = mercado.advertenciaStock(cliente);
            if (!aviso.isEmpty()) System.out.println("Stock insuficiente. " + aviso);
            System.out.println("""
                    1. Agregar unidades      2. Quitar producto      3. Deshacer
                    4. Pasar a caja          5. Cancelar compra      0. Volver""");
            switch (leer("Opción del carrito")) {
                case "1" -> agregar(cliente);
                case "2" -> {
                    String codigo = leer("Código a retirar por completo").toUpperCase(Locale.ROOT);
                    if (!mercado.eliminarProducto(cliente, codigo)) {
                        System.out.println("Ese producto no está en el carrito.");
                    }
                }
                case "3" -> {
                    if (!mercado.deshacer(cliente)) System.out.println("No hay cambios que deshacer.");
                }
                case "4" -> {
                    if (mercado.encolar(cliente)) {
                        System.out.println(cliente + " ingresó a la cola. El stock se confirma al atender.");
                    } else {
                        System.out.println("Agrega algún producto antes de pasar a caja.");
                    }
                }
                case "5" -> {
                    if (leer("¿Cancelar la compra y vaciar el carrito? (s/n)").equalsIgnoreCase("s")) {
                        mercado.cancelar(cliente);
                        System.out.println("Compra cancelada.");
                    }
                }
                case "0" -> { return; }
                default -> System.out.println("Elige una opción del 0 al 5.");
            }
        }
    }

    private void agregar(String cliente) {
        String codigo = elegirProducto();
        if (codigo == null) return;

        int cantidad = leerCantidad();
        if (cantidad > 0 && !mercado.agregarProducto(cliente, codigo, cantidad)) {
            System.out.println("La cantidad acumulada supera las existencias en estantería.");
        }
    }

    private void atender() {
        Supermercado.Atencion atencion = mercado.atenderSiguiente();
        if (atencion.compra() != null) mostrarComprobante(atencion.compra());
        System.out.println(atencion.mensaje());
    }

    private void mostrarComprobante(Compra compra) {
        System.out.println("Comprobante " + compra.getCodigo() + " | Cliente " + compra.getCodigoCliente());
        System.out.print(compra.getDetalle());
        System.out.printf("Total: S/ %.2f%n", compra.getTotalCentimos() / 100.0);
    }

    private void reponer() {
        String codigo = elegirProducto();
        if (codigo == null) return;

        int cantidad = leerCantidad();
        if (cantidad <= 0) return;
        if (mercado.reponer(codigo, cantidad)) {
            System.out.println("Estantería: " + mercado.estanteria(codigo) + " | Almacén: "
                    + mercado.almacen(codigo) + " | " + mercado.recomendacion(codigo));
        } else {
            System.out.println("No hay suficientes unidades en el almacén.");
        }
    }

    private String elegirProducto() {
        mostrar(mercado.productos());
        String codigo = leer("Código de producto o 0 para volver").toUpperCase(Locale.ROOT);
        if (codigo.equals("0")) return null;
        if (mercado.buscarProducto(codigo) != null) return codigo;
        System.out.println("Código de producto desconocido.");
        return null;
    }

    private int leerCantidad() {
        try {
            int cantidad = Integer.parseInt(leer("Unidades"));
            if (cantidad > 0) return cantidad;
        } catch (NumberFormatException e) {
            // Se usa el mismo aviso para texto, decimales y números fuera de rango.
        }
        System.out.println("Ingresa una cantidad entera mayor que cero.");
        return 0;
    }

    // La consola admite nombres sin tildes y conserva los nombres originales del modelo.
    private String leerNombre(String mensaje, List<String> opciones) {
        String texto = leer(mensaje);
        Collator comparador = Collator.getInstance(Locale.forLanguageTag("es-PE"));
        comparador.setStrength(Collator.PRIMARY);
        for (String opcion : opciones) {
            if (comparador.compare(texto, opcion.strip()) == 0) return opcion.strip();
        }
        return texto.toUpperCase(Locale.ROOT);
    }

    private String leer(String mensaje) {
        System.out.print(mensaje + ": ");
        return entrada.nextLine().strip();
    }
}
