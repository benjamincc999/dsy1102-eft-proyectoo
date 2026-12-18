package model;

public abstract class Mascota implements Facturable {
    private final String codigo;
    private String nombre;
    private int edad;
    private EstadoMascota estado;
    private Propietario propietario;

    protected Mascota(String codigo, String nombre, int edad, EstadoMascota estado, Propietario propietario) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.edad = edad;
        this.estado = estado;
        this.propietario = propietario;
    }

    public abstract String getTipo();
    public abstract String getDetallePrincipal();
    public abstract boolean getFlagEspecifico();

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public EstadoMascota getEstado() { return estado; }
    public void setEstado(EstadoMascota estado) { this.estado = estado; }
    public Propietario getPropietario() { return propietario; }
    public void setPropietario(Propietario propietario) { this.propietario = propietario; }
}
