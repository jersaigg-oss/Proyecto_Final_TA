package controlador;
import conexionBD.ConexionBD;
import modelo.Video;
import java.sql.*;
import java.util.*;

public class VideoDAOImpl implements controlador.VideoDAO {
    private final Connection conn;
    public VideoDAOImpl() { conn = ConexionBD.getInstance().getConnection(); }

    @Override
    public void alta(Video v) throws SQLException {
        String sql = "INSERT INTO Video (numeroVideo, numeroCatalogo, idSucursal, estado) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getNumeroVideo());
            ps.setString(2, v.getNumeroCatalogo());
            ps.setString(3, v.getIdSucursal());
            ps.setString(4, v.getEstado());
            ps.executeUpdate();
        }//try
    }//alta

    @Override
    public void baja(String id) throws SQLException {
        String sql = "DELETE FROM Video WHERE numeroVideo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }//try
    }//baja

    @Override
    public void cambio(Video v) throws SQLException {
        String sql = "UPDATE Video SET numeroCatalogo=?, idSucursal=?, estado=? WHERE numeroVideo=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getNumeroCatalogo());
            ps.setString(2, v.getIdSucursal());
            ps.setString(3, v.getEstado());
            ps.setString(4, v.getNumeroVideo());
            ps.executeUpdate();
        }//try
    }//cambio

    @Override
    public Video consulta(String id) throws SQLException {
        String sql = "SELECT * FROM Video WHERE numeroVideo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }//try
        return null;
    }//consulta

    @Override
    public List<Video> consultaTodos() throws SQLException {
        List<Video> lista = new ArrayList<>();
        String sql = "SELECT * FROM Video";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }//try
        return lista;
    }//consultaTodos

    private Video mapear(ResultSet rs) throws SQLException {
        return new Video(rs.getString("numeroVideo"), rs.getString("numeroCatalogo"),
                rs.getString("idSucursal"), rs.getString("estado"));
    }//mapear
}//VideoDAOImpl
