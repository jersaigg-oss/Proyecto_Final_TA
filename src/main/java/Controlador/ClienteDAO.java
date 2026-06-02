package Controlador;
import modelo.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
    void alta(Cliente c) throws SQLException;
    void baja(String id) throws SQLException;
    void cambio(Cliente c) throws SQLException;
    Cliente consulta(String id) throws SQLException;
    List<Cliente> consultaTodos() throws SQLException;
}//ClienteDAO
