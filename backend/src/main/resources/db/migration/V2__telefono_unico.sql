-- Regla de negocio: un teléfono no puede estar registrado en dos clientes distintos.
--
-- Paso 1: si ya existen teléfonos repetidos (datos cargados antes de esta regla),
-- el cliente más antiguo (id menor) conserva su teléfono y a los demás se les
-- marca el teléfono con el sufijo "-DUP-<id>" para que sea único y fácil de
-- identificar y corregir desde la pantalla de edición.
UPDATE clientes c
SET telefono = SUBSTRING(c.telefono, 1, 12) || '-DUP-' || CAST(c.id AS VARCHAR(12))
WHERE EXISTS (
    SELECT 1
    FROM clientes otro
    WHERE otro.telefono = c.telefono
      AND otro.id < c.id
);

-- Paso 2: la base de datos garantiza la unicidad aunque lleguen dos peticiones a la vez.
CREATE UNIQUE INDEX uk_clientes_telefono ON clientes (telefono);
