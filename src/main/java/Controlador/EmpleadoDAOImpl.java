package Controlador;
import Conexion.ConexionBD;
import modelo.Empleado;
import java.sql.*;
import java.util.*;

public class EmpleadoDAOImpl implements EmpleadoDAO {
    private final Connection conn;
    public EmpleadoDAOImpl() { conn = ConexionBD.getInstance().getConnection(); }

    @Override
    public void alta(Empleado e) throws SQLException {
        String sql = "INSERT INTO empleado (idEmpleado, nombre, categoria, salario, idSucursal, esGerente) VALUES (?,?,?,?,?,?)";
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

    @Override
    public List<Empleado> consultaTodos() throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT * FROM empleado";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }//try
        return lista;
    }//consultaTodos

    private Empleado mapear(ResultSet rs) throws SQLException {
        return new Empleado(
                rs.getString("idEmpleado"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getDouble("salario"),
                rs.getString("idSucursal"),
                rs.getBoolean("esGerente"));
    }//mapear
    @Override
    public void baja(String id) throws SQLException {
        String sql = "DELETE FROM empleado WHERE idEmpleado = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }//try
    }//baja

    @Override
    public void cambio(Empleado e) throws SQLException {
        String sql = "UPDATE empleado SET nombre=?, categoria=?, salario=?, idSucursal=?, esGerente=? WHERE idEmpleado=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getCategoria());
            ps.setDouble(3, e.getSalario());
            ps.setString(4, e.getIdSucursal());
            ps.setBoolean(5, e.isEsGerente());
            ps.setString(6, e.getIdEmpleado());
            ps.executeUpdate();
        }//try
    }//cambio

    @Override
    public Empleado consulta(String id) throws SQLException {
        String sql = "SELECT * FROM empleado WHERE idEmpleado = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }//try
        return null;
    }//consulta
}//EmpleadoDAOImpl
