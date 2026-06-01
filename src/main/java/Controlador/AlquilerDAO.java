package controlador;
import modelo.Alquiler;
import java.sql.SQLException;
import java.util.List;

public interface AlquilerDAO {
    void alta(Alquiler a) throws SQLException;
    void baja(String id) throws SQLException;
    void cambio(Alquiler a) throws SQLException;
    Alquiler consulta(String id) throws SQLException;
    List<Alquiler> consultaTodos() throws SQLException;
}//AlquilerDAO