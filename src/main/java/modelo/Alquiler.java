package modelo;

import java.time.LocalDate;

public class Alquiler {
    private String numeroAlquiler;
    private String idCliente;
    private String numeroVideo;
    private LocalDate fechaAlquiler;
    private LocalDate fechaDevolucion; // puede ser null si no se ha devuelto

    public Alquiler(String numeroAlquiler, String idCliente, String numeroVideo,
                    LocalDate fechaAlquiler, LocalDate fechaDevolucion) {
        this.numeroAlquiler = numeroAlquiler;
        this.idCliente = idCliente;
        this.numeroVideo = numeroVideo;
        this.fechaAlquiler = fechaAlquiler;
        this.fechaDevolucion = fechaDevolucion;
    }//Constructor

    public String getNumeroAlquiler() { return numeroAlquiler; }
    public String getIdCliente() { return idCliente; }
    public String getNumeroVideo() { return numeroVideo; }
    public LocalDate getFechaAlquiler() { return fechaAlquiler; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }

    public void setNumeroAlquiler(String numeroAlquiler) { this.numeroAlquiler = numeroAlquiler; }
    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }
    public void setNumeroVideo(String numeroVideo) { this.numeroVideo = numeroVideo; }
    public void setFechaAlquiler(LocalDate fechaAlquiler) { this.fechaAlquiler = fechaAlquiler; }
    public void setFechaDevolucion(LocalDate fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
}//Alquiler
