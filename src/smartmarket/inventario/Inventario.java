
package smartmarket.inventario;

public class Inventario {

    private final int[][] stock;

    public Inventario(int[][] inicial) {
        stock = new int[inicial.length][];

        for (int i = 0; i < inicial.length; i++) {
            stock[i] = inicial[i].clone();
        }
    }

    // Consulta las unidades disponibles en estantería
    public int consultarEstanteria(int indice) {

        if (!indiceValido(indice)) {
            return -1;
        }

        return stock[indice][0];
    }

    // Consulta las unidades disponibles en almacén
    public int consultarAlmacen(int indice) {

        if (!indiceValido(indice)) {
            return -1;
        }

        return stock[indice][1];
    }

    // Comprueba si existe suficiente stock en estantería
    public boolean hayStock(int indice, int cantidad) {

        if (!indiceValido(indice) || cantidad <= 0) {
            return false;
        }

        return stock[indice][0] >= cantidad;
    }

    // Descuenta unidades de la estantería al realizar una venta
    public boolean descontarStock(int indice, int cantidad) {

        if (!hayStock(indice, cantidad)) {
            return false;
        }

        stock[indice][0] -= cantidad;

        return true;
    }

    // Traslada productos del almacén hacia la estantería
    public boolean reponerEstanteria(int indice, int cantidad) {

        if (!indiceValido(indice) || cantidad <= 0) {
            return false;
        }

        if (stock[indice][1] < cantidad) {
            return false;
        }

        stock[indice][0] += cantidad;
        stock[indice][1] -= cantidad;

        return true;
    }

    // Muestra las existencias de todos los productos
    public String mostrarInventario() {

        StringBuilder resultado = new StringBuilder();

        resultado.append("===== INVENTARIO SMARTMARKET =====\n");

        resultado.append("Producto | Estantería | Almacén\n");

        for (int i = 0; i < stock.length; i++) {

            resultado.append("Producto ")
                    .append(i)
                    .append(" | ")
                    .append(stock[i][0])
                    .append(" unidades | ")
                    .append(stock[i][1])
                    .append(" unidades\n");
        }

        return resultado.toString();
    }

    // Comprueba que el índice corresponda a una fila válida
    private boolean indiceValido(int indice) {

        return indice >= 0
                && indice < stock.length
                && stock[indice] != null
                && stock[indice].length >= 2;
    }
}
