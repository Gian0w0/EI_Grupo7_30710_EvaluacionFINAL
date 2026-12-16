
package smartmarket.inventario;

import smartmarket.modelo.Producto;

public class Catalogo {

    private final Producto[] productos;

    public Catalogo(Producto[] productos) {
        this.productos = productos.clone();
    }

    // Busca un producto utilizando su código
    public Producto buscarPorCodigo(String codigo) {

        if (codigo == null) {
            return null;
        }

        for (int i = 0; i < productos.length; i++) {

            if (productos[i].getCodigo().equals(codigo)) {
                return productos[i];
            }
        }

        return null;
    }

    // Muestra la información de todos los productos
    public String mostrarCatalogo() {

        StringBuilder resultado = new StringBuilder();

        resultado.append("===== CATÁLOGO DE PRODUCTOS =====\n");

        for (int i = 0; i < productos.length; i++) {

            Producto p = productos[i];

            resultado.append("Código: ").append(p.getCodigo())
                    .append(" | Nombre: ").append(p.getNombre())
                    .append(" | Categoría: ").append(p.getCategoria())
                    .append(" | Precio: S/ ")
                    .append(String.format(java.util.Locale.ROOT, "%.2f",
                            p.getPrecioCentimos() / 100.0))
                    .append(" | Ubicación: ").append(p.getUbicacion())
                    .append("\n");
        }

        return resultado.toString();
    }

    // Devuelve una copia independiente del vector
    public Producto[] obtenerCopia() {
        return productos.clone();
    }
}
