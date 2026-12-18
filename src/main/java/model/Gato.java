package model;

public class Gato extends Mascota {
    private String tipoPelo;
    private boolean indoor;

    public Gato(String codigo, String nombre, int edad, EstadoMascota estado,
                Propietario propietario, String tipoPelo, boolean indoor) {
        super(codigo, nombre, edad, estado, propietario);
        this.tipoPelo = tipoPelo;
        this.indoor = indoor;
    }

    @Override
    public double calcularCosto() {
        return indoor ? 12000.0 : 16000.0;
    }

    @Override
    public String getTipo() { return "GATO"; }

    @Override
    public String getDetallePrincipal() { return tipoPelo; }

    @Override
    public boolean getFlagEspecifico() { return indoor; }

    public String getTipoPelo() { return tipoPelo; }
    public void setTipoPelo(String tipoPelo) { this.tipoPelo = tipoPelo; }
    public boolean isIndoor() { return indoor; }
    public void setIndoor(boolean indoor) { this.indoor = indoor; }
}
