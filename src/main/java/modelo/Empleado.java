package modelo;

public class Empleado {
    private String idEmpleado;
    private String nombre;
    private String categoria;
    private double salario;
    private String idSucursal;
    private boolean esGerente;

    public Empleado(String idEmpleado, String nombre, String categoria, double salario, String idSucursal, boolean esGerente) {
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.categoria = categoria;
        this.salario = salario;
        this.idSucursal = idSucursal;
        this.esGerente = esGerente;
    }//Constructor

    public String getIdEmpleado() { return idEmpleado; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getSalario() { return salario; }
    public String getIdSucursal() { return idSucursal; }
    public boolean isEsGerente() { return esGerente; }

    public void setIdEmpleado(String idEmpleado) { this.idEmpleado = idEmpleado; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setSalario(double salario) { this.salario = salario; }
    public void setIdSucursal(String idSucursal) { this.idSucursal = idSucursal; }
    public void setEsGerente(boolean esGerente) { this.esGerente = esGerente; }
}//Empleado
