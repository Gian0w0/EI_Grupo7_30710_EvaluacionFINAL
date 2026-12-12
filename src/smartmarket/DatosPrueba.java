package smartmarket;
import smartmarket.modelo.*;
public final class DatosPrueba {
    private DatosPrueba(){}
    public static Producto[] productos(){return new Producto[]{
        new Producto("P001","Arroz",450,"Abarrotes","Abarrotes",0),
        new Producto("P002","Aceite",990,"Abarrotes","Abarrotes",1),
        new Producto("P003","Leche",420,"Lácteos","Lácteos",2),
        new Producto("P004","Azúcar",380,"Abarrotes","Abarrotes",3),
        new Producto("P005","Fideos",350,"Abarrotes","Abarrotes",4),
        new Producto("P006","Yogur",500,"Lácteos","Lácteos",5),
        new Producto("P007","Agua",200,"Bebidas","Bebidas",6),
        new Producto("P008","Jugo",550,"Bebidas","Bebidas",7),
        new Producto("P009","Detergente",890,"Limpieza","Limpieza",8),
        new Producto("P010","Galletas",250,"Snacks","Snacks",9)
    };}
    public static int[][] inventario(){return new int[][]{{20,30},{10,15},{5,20},{15,25},{12,20},{8,10},{25,40},{10,12},{6,15},{15,25}};}
    public static Categoria categorias(){
        Categoria raiz=new Categoria("Supermercado"), alimentos=new Categoria("Alimentos");
        raiz.agregarSubcategoria(alimentos);
        alimentos.agregarSubcategoria(new Categoria("Abarrotes"));
        alimentos.agregarSubcategoria(new Categoria("Lácteos"));
        alimentos.agregarSubcategoria(new Categoria("Snacks"));
        raiz.agregarSubcategoria(new Categoria("Bebidas"));
        raiz.agregarSubcategoria(new Categoria("Limpieza"));
        return raiz;
    }
    public static String[] zonas(){return new String[]{"Entrada","Abarrotes","Bebidas","Lácteos","Limpieza","Snacks","Caja"};}
    public static int[][] conexiones(){return new int[][]{{0,1},{0,2},{1,3},{2,4},{3,4},{3,5},{4,6},{5,6}};}
}
