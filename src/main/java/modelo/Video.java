package modelo;

public class Video {
    private String numeroVideo;
    private String numeroCatalogo;
    private String idSucursal;
    private String estado; // "Disponible" o "Alquilado"

    public Video(String numeroVideo, String numeroCatalogo, String idSucursal, String estado) {
        this.numeroVideo = numeroVideo;
        this.numeroCatalogo = numeroCatalogo;
        this.idSucursal = idSucursal;
        this.estado = estado;
    }//Constructor

    public String getNumeroVideo() { return numeroVideo; }
    public String getNumeroCatalogo() { return numeroCatalogo; }
    public String getIdSucursal() { return idSucursal; }
    public String getEstado() { return estado; }

    public void setNumeroVideo(String numeroVideo) { this.numeroVideo = numeroVideo; }
    public void setNumeroCatalogo(String numeroCatalogo) { this.numeroCatalogo = numeroCatalogo; }
    public void setIdSucursal(String idSucursal) { this.idSucursal = idSucursal; }
    public void setEstado(String estado) { this.estado = estado; }
}//Video
