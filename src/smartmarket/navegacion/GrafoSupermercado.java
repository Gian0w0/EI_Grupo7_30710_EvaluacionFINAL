package smartmarket.navegacion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GrafoSupermercado {

    // Mapa de listas de adyacencia
    private final Map<String, List<String>> vecinos = new LinkedHashMap<>();

    public void agregarZona(String nombre) {

        if (nombre != null && !existeZona(nombre)) {
            vecinos.put(nombre, new ArrayList<>());
        }
    }

    public void agregarConexion(String origen, String destino) {

        if (!existeZona(origen) || !existeZona(destino)
                || origen.equals(destino)) {
            return;
        }

        // Cada pasillo se puede recorrer en ambos sentidos
        if (!vecinos.get(origen).contains(destino)) {
            vecinos.get(origen).add(destino);
            vecinos.get(destino).add(origen);
        }
    }

    public List<String> obtenerVecinos(String zona) {

        if (!existeZona(zona)) {
            return List.of();
        }

        return List.copyOf(vecinos.get(zona));
    }

    public boolean existeZona(String zona) {
        return vecinos.containsKey(zona);
    }

    public String mostrarMapa() {

        StringBuilder mapa = new StringBuilder();

        for (String zona : vecinos.keySet()) {
            mapa.append(zona)
                    .append(": ")
                    .append(String.join(", ", vecinos.get(zona)))
                    .append("\n");
        }

        return mapa.toString();
    }
}