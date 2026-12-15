package smartmarket.navegacion;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class BuscadorRutas {

    public List<String> buscarRuta(GrafoSupermercado grafo,
                                   String origen, String destino) {

        // Validar que ambas zonas existan
        if (!grafo.existeZona(origen) || !grafo.existeZona(destino)) {
            return List.of();
        }

        // Cola para realizar el recorrido BFS
        ArrayDeque<String> cola = new ArrayDeque<>();

        // Guardar el predecesor de cada zona visitada
        Map<String, String> anterior = new HashMap<>();

        cola.addLast(origen);
        anterior.put(origen, null);

        // Recorrido en anchura
        while (!cola.isEmpty()) {

            String actual = cola.removeFirst();

            if (actual.equals(destino)) {
                break;
            }

            for (String vecino : grafo.obtenerVecinos(actual)) {

                if (!anterior.containsKey(vecino)) {

                    anterior.put(vecino, actual);
                    cola.addLast(vecino);
                }
            }
        }

        // Si no existe un camino, devolver una lista vacía
        if (!anterior.containsKey(destino)) {
            return List.of();
        }

        // Reconstruir la ruta desde el destino hasta el origen
        LinkedList<String> ruta = new LinkedList<>();
        String zona = destino;

        while (zona != null) {
            ruta.addFirst(zona);
            zona = anterior.get(zona);
        }

        return ruta;
    }
}