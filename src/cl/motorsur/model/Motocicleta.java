package cl.motorsur.model;

public class Motocicleta extends Vehiculo {
    private final int cilindrada;
    private final String tipoUso;

    public Motocicleta(String patente, String marca, String modelo, int anio, int km, int estado, Propietario p, int cilindrada, String tipoUso) {
        super(patente, marca, modelo, anio, km, estado, p);
        this.cilindrada = cilindrada;
        this.tipoUso = tipoUso;
    }

    @Override public String getTipo() { return "MOTOCICLETA"; }
    @Override public int calcularCosto() { return 28000 + (cilindrada > 250 ? 7000 : 0); }
    @Override public Object[] datosEspecificos() { return new Object[]{cilindrada, tipoUso}; }
}
