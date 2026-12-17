-- Reglas de negocio para el teléfono:
--   1) Solo puede contener números (sin guiones, espacios ni paréntesis).
--   2) No puede estar registrado en dos clientes distintos.

-- Paso 1: dejar solo los dígitos en los teléfonos ya guardados
-- (por ejemplo "809-555-1000" pasa a ser "8095551000").
UPDATE clientes
SET telefono = REGEXP_REPLACE(telefono, '[^0-9]', '', 'g')
WHERE telefono <> REGEXP_REPLACE(telefono, '[^0-9]', '', 'g');

-- Paso 2: si después de limpiar hay teléfonos repetidos, el cliente más antiguo
-- (id menor) conserva el suyo y a los demás se les agrega el sufijo "-DUP-<id>".
-- Ese sufijo no es un teléfono válido a propósito: así el registro queda
-- identificado y la aplicación obliga a corregirlo al editar el cliente.
UPDATE clientes c
SET telefono = SUBSTRING(c.telefono, 1, 12) || '-DUP-' || CAST(c.id AS VARCHAR(12))
WHERE EXISTS (
    SELECT 1
    FROM clientes otro
    WHERE otro.telefono = c.telefono
      AND otro.id < c.id
);

-- Paso 3: la base de datos garantiza la unicidad aunque lleguen dos peticiones a la vez.
CREATE UNIQUE INDEX uk_clientes_telefono ON clientes (telefono);
