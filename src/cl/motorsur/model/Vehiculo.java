package cl.motorsur.model;

public abstract class Vehiculo {
    /** Nombres de estado_servicio; el id de la BD es la posición + 1. */
    public static final String[] ESTADOS = {"Recibido", "En reparación", "Listo", "Entregado"};

    private final String patente, marca, modelo;
    private final int anio, kilometraje, idEstado;
    private final Propietario propietario;

    protected Vehiculo(String patente, String marca, String modelo, int anio,
                       int kilometraje, int idEstado, Propietario propietario) {
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.kilometraje = kilometraje;
        this.idEstado = idEstado;
        this.propietario = propietario;
    }

    public abstract String getTipo();
    public abstract int calcularCosto();
    /** Los dos datos propios del tipo, en el orden de las columnas de su tabla. */
    public abstract Object[] datosEspecificos();

    public String getNombreEstado() { return ESTADOS[idEstado - 1]; }
    public String getPatente() { return patente; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public int getAnio() { return anio; }
    public int getKilometraje() { return kilometraje; }
    public int getIdEstado() { return idEstado; }
    public Propietario getPropietario() { return propietario; }
}
