package smartmarket.algoritmos;

import smartmarket.modelo.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BuscadorRecursivo {

    public Categoria buscarCategoria(Categoria actual, String nombre) {
        if (actual == null || actual.getNombre().equals(nombre)) {
            return actual;
        }

        // Si una rama no contiene la categoría, seguimos con la siguiente.
        for (Categoria hija : actual.getSubcategorias()) {
            Categoria encontrada = buscarCategoria(hija, nombre);
            if (encontrada != null) {
                return encontrada;
            }
        }
        return null;
    }

    public String mostrarJerarquia(Categoria actual, int nivel) {
        if (actual == null) {
            return "";
        }

        StringBuilder texto = new StringBuilder();
        texto.append("  ".repeat(nivel)).append(actual.getNombre()).append("\n");
        for (Categoria hija : actual.getSubcategorias()) {
            texto.append(mostrarJerarquia(hija, nivel + 1));
        }
        return texto.toString();
    }

    public Producto[] buscarProductosPorCategoria(Categoria actual, String nombre, Producto[] productos) {
        Categoria categoria = buscarCategoria(actual, nombre);
        if (categoria == null) {
            return new Producto[0];
        }

        Set<String> nombres = new HashSet<>();
        reunirNombres(categoria, nombres);

        // Al recorrer el arreglo una sola vez conservamos el orden original.
        List<Producto> resultado = new ArrayList<>();
        for (Producto producto : productos) {
            if (nombres.contains(producto.getCategoria())) {
                resultado.add(producto);
            }
        }
        return resultado.toArray(new Producto[0]);
    }

    private void reunirNombres(Categoria actual, Set<String> nombres) {
        nombres.add(actual.getNombre());
        for (Categoria hija : actual.getSubcategorias()) {
            reunirNombres(hija, nombres);
        }
    }

}
