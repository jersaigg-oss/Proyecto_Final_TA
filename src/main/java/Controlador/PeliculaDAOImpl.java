package controlador;
import conexionBD.ConexionBD;
import modelo.Pelicula;
import java.sql.*;
import java.util.*;

public class PeliculaDAOImpl implements controlador.PeliculaDAO {
    private final Connection conn;
    public PeliculaDAOImpl() { conn = ConexionBD.getInstance().getConnection(); }

    @Override
    public void alta(Pelicula p) throws SQLException {
        String sql = "INSERT INTO Pelicula (numeroCatalogo, titulo, categoria, alquilerDiario, costo, director, actoresPrincipales) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNumeroCatalogo());
            ps.setString(2, p.getTitulo());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getAlquilerDiario());
            ps.setDouble(5, p.getCosto());
            ps.setString(6, p.getDirector());
            ps.setString(7, p.getActoresPrincipales());
            ps.executeUpdate();
        }//try
    }//alta

    @Override
    public void baja(String id) throws SQLException {
        String sql = "DELETE FROM Pelicula WHERE numeroCatalogo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }//try
    }//baja

    @Override
    public void cambio(Pelicula p) throws SQLException {
        String sql = "UPDATE Pelicula SET titulo=?, categoria=?, alquilerDiario=?, costo=?, director=?, actoresPrincipales=? WHERE numeroCatalogo=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTitulo());
            ps.setString(2, p.getCategoria());
            ps.setDouble(3, p.getAlquilerDiario());
            ps.setDouble(4, p.getCosto());
            ps.setString(5, p.getDirector());
            ps.setString(6, p.getActoresPrincipales());
            ps.setString(7, p.getNumeroCatalogo());
            ps.executeUpdate();
        }//try
    }//cambio

    @Override
    public Pelicula consulta(String id) throws SQLException {
        String sql = "SELECT * FROM Pelicula WHERE numeroCatalogo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }//try
        return null;
    }//consulta

    @Override
    public List<Pelicula> consultaTodos() throws SQLException {
        List<Pelicula> lista = new ArrayList<>();
        String sql = "SELECT * FROM Pelicula";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }//try
        return lista;
    }//consultaTodos

    private Pelicula mapear(ResultSet rs) throws SQLException {
        return new Pelicula(rs.getString("numeroCatalogo"), rs.getString("titulo"),
                rs.getString("categoria"), rs.getDouble("alquilerDiario"),
                rs.getDouble("costo"), rs.getString("director"), rs.getString("actoresPrincipales"));
    }//mapear
}//PeliculaDAOImpl
