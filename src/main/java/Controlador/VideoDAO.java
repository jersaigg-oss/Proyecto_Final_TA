package Controlador;
import modelo.Video;
import java.sql.SQLException;
import java.util.List;

public interface VideoDAO {
    void alta(Video v) throws SQLException;
    void baja(String id) throws SQLException;
    void cambio(Video v) throws SQLException;
    Video consulta(String id) throws SQLException;
    List<Video> consultaTodos() throws SQLException;
}//VideoDAO