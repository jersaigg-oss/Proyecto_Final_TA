package Controlador;
import modelo.Empleado;
import java.sql.SQLException;
import java.util.List;

public interface EmpleadoDAO {
    void alta(Empleado e) throws SQLException;
    void baja(String id) throws SQLException;
    void cambio(Empleado e) throws SQLException;
    Empleado consulta(String id) throws SQLException;
    List<Empleado> consultaTodos() throws SQLException;
}//EmpleadoDAO