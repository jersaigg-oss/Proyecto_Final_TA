package modelo;

public class Pelicula {
    private String numeroCatalogo;
    private String titulo;
    private String categoria;
    private double alquilerDiario;
    private double costo;
    private String director;
    private String actoresPrincipales;

    public Pelicula(String numeroCatalogo, String titulo, String categoria, double alquilerDiario, double costo, String director, String actoresPrincipales) {
        this.numeroCatalogo = numeroCatalogo;
        this.titulo = titulo;
        this.categoria = categoria;
        this.alquilerDiario = alquilerDiario;
        this.costo = costo;
        this.director = director;
        this.actoresPrincipales = actoresPrincipales;
    }//Constructor

    public String getNumeroCatalogo() { return numeroCatalogo; }
    public String getTitulo() { return titulo; }
    public String getCategoria() { return categoria; }
    public double getAlquilerDiario() { return alquilerDiario; }
    public double getCosto() { return costo; }
    public String getDirector() { return director; }
    public String getActoresPrincipales() { return actoresPrincipales; }

    public void setNumeroCatalogo(String numeroCatalogo) { this.numeroCatalogo = numeroCatalogo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setAlquilerDiario(double alquilerDiario) { this.alquilerDiario = alquilerDiario; }
    public void setCosto(double costo) { this.costo = costo; }
    public void setDirector(String director) { this.director = director; }
    public void setActoresPrincipales(String actoresPrincipales) { this.actoresPrincipales = actoresPrincipales; }
}//Pelicula
