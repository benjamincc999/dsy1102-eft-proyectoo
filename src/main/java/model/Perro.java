package model;

public class Perro extends Mascota {
    private String raza;
    private boolean esGrande;

    public Perro(String codigo, String nombre, int edad, EstadoMascota estado,
                 Propietario propietario, String raza, boolean esGrande) {
        super(codigo, nombre, edad, estado, propietario);
        this.raza = raza;
        this.esGrande = esGrande;
    }

    @Override
    public double calcularCosto() {
        return esGrande ? 22000.0 : 15000.0;
    }

    @Override
    public String getTipo() { return "PERRO"; }

    @Override
    public String getDetallePrincipal() { return raza; }

    @Override
    public boolean getFlagEspecifico() { return esGrande; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }
    public boolean isEsGrande() { return esGrande; }
    public void setEsGrande(boolean esGrande) { this.esGrande = esGrande; }
}
