package Controlador;
import modelo.Sucursal;
import java.sql.SQLException;
import java.util.List;

public interface SucursalDAO {
    void alta(Sucursal s) throws SQLException;
    void baja(String id) throws SQLException;
    void cambio(Sucursal s) throws SQLException;
    Sucursal consulta(String id) throws SQLException;
    List<Sucursal> consultaTodos() throws SQLException;
}//SucursalDAO
