package smartmarket.decision;

public class NodoDecision {
    public enum Condicion { ESTANTERIA_MAYOR_5, ALMACEN_MAYOR_0, ESTANTERIA_CERO }

    private Condicion condicion;
    private String recomendacion;
    private NodoDecision si;
    private NodoDecision no;

    public NodoDecision(Condicion condicion) {
        this.condicion = condicion;
    }

    public NodoDecision(String recomendacion) {
        this.recomendacion = recomendacion;
    }

    public boolean esHoja() {
        return condicion == null;
    }

    public Condicion getCondicion() {
        return condicion;
    }

    public String getRecomendacion() {
        return recomendacion;
    }

    public NodoDecision getSi() {
        return si;
    }

    public void setSi(NodoDecision si) {
        this.si = si;
    }

    public NodoDecision getNo() {
        return no;
    }

    public void setNo(NodoDecision no) {
        this.no = no;
    }
}
