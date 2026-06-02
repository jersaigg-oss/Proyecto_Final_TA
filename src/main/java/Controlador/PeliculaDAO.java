package Controlador;
import modelo.Pelicula;
import java.sql.SQLException;
import java.util.List;

public interface PeliculaDAO {
    void alta(Pelicula p) throws SQLException;
    void baja(String id) throws SQLException;
    void cambio(Pelicula p) throws SQLException;
    Pelicula consulta(String id) throws SQLException;
    List<Pelicula> consultaTodos() throws SQLException;
}//PeliculaDAO
