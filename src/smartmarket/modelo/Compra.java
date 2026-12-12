package smartmarket.modelo;

public final class Compra {
    private final String codigo, codigoCliente, detalle;
    private final int totalCentimos;
    public Compra(String codigo,String codigoCliente,String detalle,int totalCentimos){
        this.codigo=codigo;this.codigoCliente=codigoCliente;this.detalle=detalle;this.totalCentimos=totalCentimos;
    }
    public String getCodigo(){return codigo;}
    public String getCodigoCliente(){return codigoCliente;}
    public String getDetalle(){return detalle;}
    public int getTotalCentimos(){return totalCentimos;}
}
