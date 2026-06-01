package controlador;
import conexionBD.ConexionBD;
import modelo.Sucursal;
import java.sql.*;
import java.util.*;

public class SucursalDAOImpl implements SucursalDAO {
    private final Connection conn;
    public SucursalDAOImpl() { conn = ConexionBD.getInstance().getConnection(); }

    @Override
    public void alta(Sucursal s) throws SQLException {
        String sql = "INSERT INTO Sucursal (idSucursal, calle, ciudad, estado, codigoPostal, telefono) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getIdSucursal());
            ps.setString(2, s.getCalle());
            ps.setString(3, s.getCiudad());
            ps.setString(4, s.getEstado());
            ps.setString(5, s.getCodigoPostal());
            ps.setString(6, s.getTelefono());
            ps.executeUpdate();
        }//try
    }//alta

    @Override
    public void baja(String id) throws SQLException {
        String sql = "DELETE FROM Sucursal WHERE idSucursal = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }//try
    }//baja

    @Override
    public void cambio(Sucursal s) throws SQLException {
        String sql = "UPDATE Sucursal SET calle=?, ciudad=?, estado=?, codigoPostal=?, telefono=? WHERE idSucursal=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getCalle());
            ps.setString(2, s.getCiudad());
            ps.setString(3, s.getEstado());
            ps.setString(4, s.getCodigoPostal());
            ps.setString(5, s.getTelefono());
            ps.setString(6, s.getIdSucursal());
            ps.executeUpdate();
        }//try
    }//cambio

    @Override
    public Sucursal consulta(String id) throws SQLException {
        String sql = "SELECT * FROM Sucursal WHERE idSucursal = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }//try
        return null;
    }//consulta

    @Override
    public List<Sucursal> consultaTodos() throws SQLException {
        List<Sucursal> lista = new ArrayList<>();
        String sql = "SELECT * FROM Sucursal";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }//try
        return lista;
    }//consultaTodos

    private Sucursal mapear(ResultSet rs) throws SQLException {
        return new Sucursal(rs.getString("idSucursal"), rs.getString("calle"),
                rs.getString("ciudad"), rs.getString("estado"),
                rs.getString("codigoPostal"), rs.getString("telefono"));
    }//mapear
}//SucursalDAOImpl
