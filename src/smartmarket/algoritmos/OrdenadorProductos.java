
package smartmarket.algoritmos;

import smartmarket.modelo.Producto;

public class OrdenadorProductos {

    // Ordena los productos de menor a mayor precio
    public Producto[] mergeSort(Producto[] productos) {

        if (productos == null) {
            return null;
        }

        // Creamos una copia para no modificar el vector original
        Producto[] copia = productos.clone();

        if (copia.length <= 1) {
            return copia;
        }

        return ordenar(copia);
    }

    // Divide recursivamente el vector y ordena sus partes
    private Producto[] ordenar(Producto[] productos) {

        if (productos.length <= 1) {
            return productos;
        }

        int medio = productos.length / 2;

        Producto[] izquierda = new Producto[medio];
        Producto[] derecha = new Producto[productos.length - medio];

        for (int i = 0; i < medio; i++) {
            izquierda[i] = productos[i];
        }

        for (int i = medio; i < productos.length; i++) {
            derecha[i - medio] = productos[i];
        }

        izquierda = ordenar(izquierda);
        derecha = ordenar(derecha);

        return mezclar(izquierda, derecha);
    }

    // Combina las dos mitades en orden ascendente
    private Producto[] mezclar(Producto[] izquierda, Producto[] derecha) {

        Producto[] resultado =
                new Producto[izquierda.length + derecha.length];

        int i = 0;
        int j = 0;
        int k = 0;

        while (i < izquierda.length && j < derecha.length) {

            if (izquierda[i].getPrecioCentimos()
                    <= derecha[j].getPrecioCentimos()) {

                resultado[k] = izquierda[i];
                i++;

            } else {

                resultado[k] = derecha[j];
                j++;
            }

            k++;
        }

        while (i < izquierda.length) {
            resultado[k] = izquierda[i];
            i++;
            k++;
        }

        while (j < derecha.length) {
            resultado[k] = derecha[j];
            j++;
            k++;
        }

        return resultado;
    }
}
