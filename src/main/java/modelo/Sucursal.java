package modelo;

public class Sucursal {
    private String idSucursal;
    private String calle;
    private String ciudad;
    private String estado;
    private String codigoPostal;
    private String telefono;

    public Sucursal(String idSucursal, String calle, String ciudad, String estado, String codigoPostal, String telefono) {
        this.idSucursal = idSucursal;
        this.calle = calle;
        this.ciudad = ciudad;
        this.estado = estado;
        this.codigoPostal = codigoPostal;
        this.telefono = telefono;
    }//Constructor

    public String getIdSucursal() { return idSucursal; }
    public String getCalle() { return calle; }
    public String getCiudad() { return ciudad; }
    public String getEstado() { return estado; }
    public String getCodigoPostal() { return codigoPostal; }
    public String getTelefono() { return telefono; }

    public void setIdSucursal(String idSucursal) { this.idSucursal = idSucursal; }
    public void setCalle(String calle) { this.calle = calle; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}//Sucursal
