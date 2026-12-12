package smartmarket.modelo;
import java.util.*;
public class Categoria {
    private final String nombre;
    private final List<Categoria> subcategorias = new ArrayList<>();
    public Categoria(String nombre){this.nombre=nombre;}
    public String getNombre(){return nombre;}
    public List<Categoria> getSubcategorias(){return Collections.unmodifiableList(subcategorias);}
    public void agregarSubcategoria(Categoria hija){subcategorias.add(hija);}
}
