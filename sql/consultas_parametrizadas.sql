-- Sentencias parametrizadas de referencia para DAO (JDBC)

-- Buscar en tiempo real por patente o nombre/RUT del propietario (RF3)
SELECT *
FROM vw_vehiculos_mantencion
WHERE patente LIKE ?
   OR rut_propietario LIKE ?
   OR nombre_propietario LIKE ?
ORDER BY patente ASC;

-- Verificar limite de vehiculos por propietario (R2)
SELECT COUNT(*) AS total_vehiculos
FROM vehiculo
WHERE id_propietario = ?;

-- Insertar vehiculo base (RF1)
INSERT INTO vehiculo (patente, id_propietario, id_estado, tipo_vehiculo, marca, modelo, anio_fabricacion, kilometraje)
VALUES (?, ?, ?, ?, ?, ?, ?, ?);

-- Actualizar vehiculo sin modificar patente (RF4)
UPDATE vehiculo
SET id_propietario   = ?,
    id_estado        = ?,
    marca            = ?,
    modelo           = ?,
    anio_fabricacion = ?,
    kilometraje      = ?
WHERE patente = ?;

-- Eliminar vehiculo por patente (RF5)
DELETE FROM vehiculo
WHERE patente = ?;
