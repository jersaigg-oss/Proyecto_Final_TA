package controlador;
import conexionBD.ConexionBD;
import modelo.Alquiler;
import java.sql.*;
import java.util.*;

public class AlquilerDAOImpl implements controlador.AlquilerDAO {
    private final Connection conn;
    public AlquilerDAOImpl() { conn = ConexionBD.getInstance().getConnection(); }

    @Override
    public void alta(Alquiler a) throws SQLException {
        String sql = "INSERT INTO Alquiler (numeroAlquiler, idCliente, numeroVideo, fechaAlquiler, fechaDevolucion) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getNumeroAlquiler());
            ps.setString(2, a.getIdCliente());
            ps.setString(3, a.getNumeroVideo());
            ps.setDate(4, Date.valueOf(a.getFechaAlquiler()));
            ps.setDate(5, a.getFechaDevolucion() != null ? Date.valueOf(a.getFechaDevolucion()) : null);
            ps.executeUpdate();
        }//try
    }//alta

    @Override
    public void baja(String id) throws SQLException {
        String sql = "DELETE FROM Alquiler WHERE numeroAlquiler = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }//try
    }//baja

    @Override
    public void cambio(Alquiler a) throws SQLException {
        String sql = "UPDATE Alquiler SET idCliente=?, numeroVideo=?, fechaAlquiler=?, fechaDevolucion=? WHERE numeroAlquiler=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getIdCliente());
            ps.setString(2, a.getNumeroVideo());
            ps.setDate(3, Date.valueOf(a.getFechaAlquiler()));
            ps.setDate(4, a.getFechaDevolucion() != null ? Date.valueOf(a.getFechaDevolucion()) : null);
            ps.setString(5, a.getNumeroAlquiler());
            ps.executeUpdate();
        }//try
    }//cambio

    @Override
    public Alquiler consulta(String id) throws SQLException {
        String sql = "SELECT * FROM Alquiler WHERE numeroAlquiler = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }//try
        return null;
    }//consulta

    @Override
    public List<Alquiler> consultaTodos() throws SQLException {
        List<Alquiler> lista = new ArrayList<>();
        String sql = "SELECT * FROM Alquiler";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }//try
        return lista;
    }//consultaTodos

    private Alquiler mapear(ResultSet rs) throws SQLException {
        Date dev = rs.getDate("fechaDevolucion");
        return new Alquiler(rs.getString("numeroAlquiler"), rs.getString("idCliente"),
                rs.getString("numeroVideo"), rs.getDate("fechaAlquiler").toLocalDate(),
                dev != null ? dev.toLocalDate() : null);
    }//mapear
}//AlquilerDAOImpl
