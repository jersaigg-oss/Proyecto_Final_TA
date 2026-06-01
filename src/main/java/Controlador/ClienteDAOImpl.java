package controlador;
import conexionBD.ConexionBD;
import modelo.Cliente;
import java.sql.*;
import java.util.*;

public class ClienteDAOImpl implements controlador.ClienteDAOImpl {
    private final Connection conn;
    public ClienteDAOImpl() { conn = ConexionBD.getInstance().getConnection(); }

    @Override
    public void alta(Cliente c) throws SQLException {
        String sql = "INSERT INTO Cliente (idCliente, nombre, apellido, calle, ciudad, estado, codigoPostal, fechaRegistro, idSucursal) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getIdCliente());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellido());
            ps.setString(4, c.getCalle());
            ps.setString(5, c.getCiudad());
            ps.setString(6, c.getEstado());
            ps.setString(7, c.getCodigoPostal());
            ps.setDate(8, Date.valueOf(c.getFechaRegistro()));
            ps.setString(9, c.getIdSucursal());
            ps.executeUpdate();
        }//try
    }//alta

    @Override
    public void baja(String id) throws SQLException {
        String sql = "DELETE FROM Cliente WHERE idCliente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }//try
    }//baja

    @Override
    public void cambio(Cliente c) throws SQLException {
        String sql = "UPDATE Cliente SET nombre=?, apellido=?, calle=?, ciudad=?, estado=?, codigoPostal=?, fechaRegistro=?, idSucursal=? WHERE idCliente=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setString(3, c.getCalle());
            ps.setString(4, c.getCiudad());
            ps.setString(5, c.getEstado());
            ps.setString(6, c.getCodigoPostal());
            ps.setDate(7, Date.valueOf(c.getFechaRegistro()));
            ps.setString(8, c.getIdSucursal());
            ps.setString(9, c.getIdCliente());
            ps.executeUpdate();
        }//try
    }//cambio

    @Override
    public Cliente consulta(String id) throws SQLException {
        String sql = "SELECT * FROM Cliente WHERE idCliente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }//try
        return null;
    }//consulta

    @Override
    public List<Cliente> consultaTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM Cliente";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }//try
        return lista;
    }//consultaTodos

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString("idCliente"), rs.getString("nombre"),
                rs.getString("apellido"), rs.getString("calle"),
                rs.getString("ciudad"), rs.getString("estado"),
                rs.getString("codigoPostal"), rs.getDate("fechaRegistro").toLocalDate(),
                rs.getString("idSucursal"));
    }//mapear
}//ClienteDAOImpl
