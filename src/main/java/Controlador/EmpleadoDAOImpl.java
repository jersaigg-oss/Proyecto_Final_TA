package controlador;
import conexionBD.ConexionBD;
import modelo.Empleado;
import java.sql.*;
import java.util.*;

public class EmpleadoDAOImpl implements controlador.EmpleadoDAO {
    private final Connection conn;
    public EmpleadoDAOImpl() { conn = ConexionBD.getInstance().getConnection(); }

    @Override
    public void alta(Empleado e) throws SQLException {
        String sql = "INSERT INTO Empleado (idEmpleado, nombre, categoria, salario, idSucursal, esGerente) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getIdEmpleado());
            ps.setString(2, e.getNombre());
            ps.setString(3, e.getCategoria());
            ps.setDouble(4, e.getSalario());
            ps.setString(5, e.getIdSucursal());
            ps.setBoolean(6, e.isEsGerente());
            ps.executeUpdate();
        }//try
    }//alta
