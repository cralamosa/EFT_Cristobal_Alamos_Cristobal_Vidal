package cl.motorsur.model;

/** Propietario junto con la cantidad de vehículos que tiene en el taller (vista secundaria). */
public record ResumenPropietario(Propietario propietario, int vehiculos) {
}
