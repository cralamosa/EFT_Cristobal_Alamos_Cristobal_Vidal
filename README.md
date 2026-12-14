# Taller MotorSur (EFT DSY1102)

Ejecutar la clase `cl.motorsur.Launcher` (o `mvn javafx:run`). Aplicación JavaFX (FXML) + JDBC/MySQL para gestionar vehículos de un taller.

## Arquitectura

| Capa | Paquete / carpeta | Contenido |
|------|-------------------|-----------|
| Vista | `src/cl/motorsur/ui` (*.fxml), `cl.motorsur.ui` | `Vehiculos.fxml`, `DetalleVehiculo.fxml`, `Propietarios.fxml` y sus controladores |
| Servicio | `cl.motorsur.service` | `Validador` |
| Acceso a datos (DAO) | `cl.motorsur.dao` | `GenericDAO<T,ID>` → `VehiculoDAO`, `PropietarioDAO` (interfaces) → `VehiculoDAOImpl`, `PropietarioDAOImpl` (JDBC) |
| Modelo | `cl.motorsur.model` | `Vehiculo` (abstracta) → `Auto`, `Motocicleta`, `Camion`; `Propietario`, `ResumenPropietario` |
| BD | `sql/` | Esquema 3FN, vista de costos, consultas parametrizadas |

Los controladores solo conocen las **interfaces** DAO, no JDBC.
**Sobrecarga:** `VehiculoDAO.buscar(String)` y `VehiculoDAO.buscar(String, String tipo)`.
**Vistas secundarias:** detalle del vehículo (doble clic o *Ver detalle*) y listado de propietarios.
**MER:** `docs/MER.png` (fuente Mermaid en `docs/MER.mmd`).

## Ejecutar

```bash
mysql -u root -p < sql/motorsur_schema.sql
export DB_USER=root DB_PASSWORD=tu_password
mvn javafx:run
```
Requiere JDK 17+ y MySQL 8.
