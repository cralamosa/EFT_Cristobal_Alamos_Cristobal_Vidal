package cl.motorsur.model;

public class Auto extends Vehiculo {
    private final int puertas;
    private final String combustible;

    public Auto(String patente, String marca, String modelo, int anio, int km, int estado, Propietario p, int puertas, String combustible) {
        super(patente, marca, modelo, anio, km, estado, p);
        this.puertas = puertas;
        this.combustible = combustible;
    }

    @Override public String getTipo() { return "AUTO"; }
    @Override public int calcularCosto() { return 45000 + switch (combustible) { case "Diésel" -> 12000; case "Eléctrico" -> -10000; default -> 0; }; }
    @Override public Object[] datosEspecificos() { return new Object[]{puertas, combustible}; }
}
