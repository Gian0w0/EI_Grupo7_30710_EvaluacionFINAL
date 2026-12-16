package smartmarket.decision;

public class ArbolDecision {
    private NodoDecision raiz;

    public ArbolDecision() {
        construirArbol();
    }

    private void construirArbol() {
        raiz = new NodoDecision(NodoDecision.Condicion.ESTANTERIA_MAYOR_5);
        raiz.setSi(new NodoDecision("Stock suficiente"));

        NodoDecision nodoEstanteriaCero = new NodoDecision(NodoDecision.Condicion.ESTANTERIA_CERO);
        raiz.setNo(nodoEstanteriaCero);

        NodoDecision nodoAlmacenSiCero = new NodoDecision(NodoDecision.Condicion.ALMACEN_MAYOR_0);
        nodoEstanteriaCero.setSi(nodoAlmacenSiCero);
        nodoAlmacenSiCero.setSi(new NodoDecision("Reposición urgente"));
        nodoAlmacenSiCero.setNo(new NodoDecision("Compra urgente al proveedor"));

        NodoDecision nodoAlmacenSiBajo = new NodoDecision(NodoDecision.Condicion.ALMACEN_MAYOR_0);
        nodoEstanteriaCero.setNo(nodoAlmacenSiBajo);
        nodoAlmacenSiBajo.setSi(new NodoDecision("Reponer pronto"));
        nodoAlmacenSiBajo.setNo(new NodoDecision("Solicitar al proveedor"));
    }

    public String evaluar(int estanteria, int almacen) {
        if (estanteria < 0 || almacen < 0) {
            throw new IllegalArgumentException("Las cantidades no pueden ser negativas");
        }
        return evaluarNodo(raiz, estanteria, almacen);
    }

    private String evaluarNodo(NodoDecision nodo, int estanteria, int almacen) {
        if (nodo.esHoja()) {
            return nodo.getRecomendacion();
        }

        boolean resultado = false;
        switch (nodo.getCondicion()) {
            case ESTANTERIA_MAYOR_5:
                resultado = estanteria > 5;
                break;
            case ESTANTERIA_CERO:
                resultado = estanteria == 0;
                break;
            case ALMACEN_MAYOR_0:
                resultado = almacen > 0;
                break;
        }

        if (resultado) {
            return evaluarNodo(nodo.getSi(), estanteria, almacen);
        } else {
            return evaluarNodo(nodo.getNo(), estanteria, almacen);
        }
    }
}
