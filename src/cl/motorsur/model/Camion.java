package cl.motorsur.model;

public class Camion extends Vehiculo {
    private final double carga;
    private final int ejes;

    public Camion(String patente, String marca, String modelo, int anio, int km, int estado, Propietario p, double carga, int ejes) {
        super(patente, marca, modelo, anio, km, estado, p);
        this.carga = carga;
        this.ejes = ejes;
    }

    @Override public String getTipo() { return "CAMION"; }
    @Override public int calcularCosto() { return 80000 + ejes * 15000; }
    @Override public Object[] datosEspecificos() { return new Object[]{carga, ejes}; }
}
