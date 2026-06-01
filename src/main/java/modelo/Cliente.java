package modelo;

import java.time.LocalDate;

public class Cliente {
    private String idCliente;
    private String nombre;
    private String apellido;
    private String calle;
    private String ciudad;
    private String estado;
    private String codigoPostal;
    private LocalDate fechaRegistro;
    private String idSucursal;

    public Cliente(String idCliente, String nombre, String apellido, String calle, String ciudad,
                   String estado, String codigoPostal, LocalDate fechaRegistro, String idSucursal) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.apellido = apellido;
        this.calle = calle;
        this.ciudad = ciudad;
        this.estado = estado;
        this.codigoPostal = codigoPostal;
        this.fechaRegistro = fechaRegistro;
        this.idSucursal = idSucursal;
    }//Constructor

    public String getIdCliente() { return idCliente; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getCalle() { return calle; }
    public String getCiudad() { return ciudad; }
    public String getEstado() { return estado; }
    public String getCodigoPostal() { return codigoPostal; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public String getIdSucursal() { return idSucursal; }

    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public void setCalle(String calle) { this.calle = calle; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public void setIdSucursal(String idSucursal) { this.idSucursal = idSucursal; }
}//Cliente
