import { useEffect, useState } from 'react';
import {
  TIPOS_DIRECCION,
  emptyDireccion,
  soloDigitos,
  validateClienteForm,
  validateDireccionForm,
} from '../utils/formatters.js';

export default function ClienteModal({ open, cliente, onClose, onSave }) {
  const isEditing = Boolean(cliente?.id);

  const [form, setForm] = useState({
    nombre: '',
    apellido: '',
    documentoIdentidad: '',
    correo: '',
    telefono: '',
    activo: true,
    direcciones: [],
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!open) return;
    setErrors({});
    setServerError('');
    if (cliente) {
      setForm({
        nombre: cliente.nombre || '',
        apellido: cliente.apellido || '',
        documentoIdentidad: cliente.documentoIdentidad || '',
        correo: cliente.correo || '',
        telefono: cliente.telefono || '',
        activo: cliente.activo ?? true,
        direcciones: [],
      });
    } else {
      setForm({
        nombre: '',
        apellido: '',
        documentoIdentidad: '',
        correo: '',
        telefono: '',
        activo: true,
        direcciones: [emptyDireccion(true)],
      });
    }
  }, [open, cliente]);

  if (!open) return null;

  const handleFieldChange = (field, value) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleAddInitialDir = () => {
    setForm((prev) => ({
      ...prev,
      direcciones: [...prev.direcciones, emptyDireccion(prev.direcciones.length === 0)],
    }));
  };

  const handleRemoveInitialDir = (index) => {
    setForm((prev) => {
      const next = prev.direcciones.filter((_, i) => i !== index);
      if (next.length > 0 && !next.some((d) => d.principal)) {
        next[0] = { ...next[0], principal: true };
      }
      return { ...prev, direcciones: next };
    });
  };

  const handleDirChange = (index, field, value) => {
    setForm((prev) => {
      const next = prev.direcciones.map((dir, i) => {
        if (field === 'principal' && value === true) {
          return { ...dir, principal: i === index };
        }
        return i === index ? { ...dir, [field]: value } : dir;
      });
      return { ...prev, direcciones: next };
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validationErrors = validateClienteForm(form);

    if (!isEditing) {
      form.direcciones.forEach((dir, idx) => {
        const dirErrors = validateDireccionForm(dir);
        Object.entries(dirErrors).forEach(([key, msg]) => {
          validationErrors[`direcciones[${idx}].${key}`] = msg;
        });
      });
    }

    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setSaving(true);
    setServerError('');
    try {
      const payload = {
        nombre: form.nombre.trim(),
        apellido: form.apellido.trim(),
        documentoIdentidad: form.documentoIdentidad.trim(),
        correo: form.correo.trim(),
        telefono: form.telefono.trim(),
        activo: form.activo,
        ...(isEditing ? {} : { direcciones: form.direcciones }),
      };
      await onSave(payload);
    } catch (err) {
      setServerError(err.message || 'No se pudo guardar el cliente');
      if (err.fieldErrors && Object.keys(err.fieldErrors).length > 0) {
        setErrors(err.fieldErrors);
      }
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card modal-wide" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div>
            <h2>{isEditing ? 'Editar cliente' : 'Registrar nuevo cliente'}</h2>
            <p className="muted">
              {isEditing
                ? 'Actualiza los datos generales del cliente.'
                : 'Completa los datos del cliente y opcionalmente sus N direcciones iniciales.'}
            </p>
          </div>
          <button type="button" className="btn-icon" onClick={onClose} aria-label="Cerrar">
            ✕
          </button>
        </div>

        {serverError && <div className="alert alert-error">{serverError}</div>}

        <form onSubmit={handleSubmit} className="modal-body">
          <div className="form-grid">
            <label className="field">
              <span>Nombre *</span>
              <input
                value={form.nombre}
                onChange={(e) => handleFieldChange('nombre', e.target.value)}
                placeholder="Ej. Jaroly"
              />
              {errors.nombre && <small className="field-error">{errors.nombre}</small>}
            </label>

            <label className="field">
              <span>Apellido *</span>
              <input
                value={form.apellido}
                onChange={(e) => handleFieldChange('apellido', e.target.value)}
                placeholder="Ej. Polanco"
              />
              {errors.apellido && <small className="field-error">{errors.apellido}</small>}
            </label>

            <label className="field">
              <span>Documento de identidad *</span>
              <input
                value={form.documentoIdentidad}
                onChange={(e) => handleFieldChange('documentoIdentidad', e.target.value)}
                placeholder="001-0000000-0"
              />
              {errors.documentoIdentidad && (
                <small className="field-error">{errors.documentoIdentidad}</small>
              )}
            </label>

            <label className="field">
              <span>Correo electrónico *</span>
              <input
                type="email"
                value={form.correo}
                onChange={(e) => handleFieldChange('correo', e.target.value)}
                placeholder="cliente@empresa.com"
              />
              {errors.correo && <small className="field-error">{errors.correo}</small>}
            </label>

            <label className="field">
              <span>Teléfono *</span>
              <input
                value={form.telefono}
                onChange={(e) => handleFieldChange('telefono', soloDigitos(e.target.value))}
                inputMode="numeric"
                maxLength={15}
                placeholder="8095550100"
              />
              {errors.telefono && <small className="field-error">{errors.telefono}</small>}
            </label>

            <label className="field checkbox-field">
              <input
                type="checkbox"
                checked={form.activo}
                onChange={(e) => handleFieldChange('activo', e.target.checked)}
              />
              <span>Cliente activo</span>
            </label>
          </div>

          {!isEditing && (
            <div className="nested-section">
              <div className="nested-header">
                <h3>Direcciones iniciales ({form.direcciones.length})</h3>
                <button type="button" className="btn btn-secondary btn-sm" onClick={handleAddInitialDir}>
                  + Agregar dirección
                </button>
              </div>

              {form.direcciones.length === 0 && (
                <p className="muted">Puedes guardar el cliente sin direcciones y agregarlas luego.</p>
              )}

              {form.direcciones.map((dir, index) => (
                <div className="nested-card" key={index}>
                  <div className="nested-card-header">
                    <strong>Dirección #{index + 1}</strong>
                    <div className="row-actions">
                      <label className="checkbox-inline">
                        <input
                          type="checkbox"
                          checked={dir.principal}
                          onChange={(e) => handleDirChange(index, 'principal', e.target.checked)}
                        />
                        <span>Principal</span>
                      </label>
                      <button
                        type="button"
                        className="btn btn-danger-ghost btn-sm"
                        onClick={() => handleRemoveInitialDir(index)}
                      >
                        Quitar
                      </button>
                    </div>
                  </div>

                  <div className="form-grid">
                    <label className="field">
                      <span>Tipo *</span>
                      <select
                        value={dir.tipo}
                        onChange={(e) => handleDirChange(index, 'tipo', e.target.value)}
                      >
                        {TIPOS_DIRECCION.map((t) => (
                          <option key={t.value} value={t.value}>
                            {t.label}
                          </option>
                        ))}
                      </select>
                    </label>

                    <label className="field">
                      <span>Calle *</span>
                      <input
                        value={dir.calle}
                        onChange={(e) => handleDirChange(index, 'calle', e.target.value)}
                        placeholder="Av. Winston Churchill"
                      />
                      {errors[`direcciones[${index}].calle`] && (
                        <small className="field-error">{errors[`direcciones[${index}].calle`]}</small>
                      )}
                    </label>

                    <label className="field">
                      <span>Número *</span>
                      <input
                        value={dir.numero}
                        onChange={(e) => handleDirChange(index, 'numero', e.target.value)}
                        placeholder="100"
                      />
                      {errors[`direcciones[${index}].numero`] && (
                        <small className="field-error">{errors[`direcciones[${index}].numero`]}</small>
                      )}
                    </label>

                    <label className="field">
                      <span>Sector *</span>
                      <input
                        value={dir.sector}
                        onChange={(e) => handleDirChange(index, 'sector', e.target.value)}
                        placeholder="Piantini"
                      />
                      {errors[`direcciones[${index}].sector`] && (
                        <small className="field-error">{errors[`direcciones[${index}].sector`]}</small>
                      )}
                    </label>

                    <label className="field">
                      <span>Ciudad *</span>
                      <input
                        value={dir.ciudad}
                        onChange={(e) => handleDirChange(index, 'ciudad', e.target.value)}
                        placeholder="Santo Domingo"
                      />
                      {errors[`direcciones[${index}].ciudad`] && (
                        <small className="field-error">{errors[`direcciones[${index}].ciudad`]}</small>
                      )}
                    </label>

                    <label className="field">
                      <span>Provincia *</span>
                      <input
                        value={dir.provincia}
                        onChange={(e) => handleDirChange(index, 'provincia', e.target.value)}
                        placeholder="Distrito Nacional"
                      />
                      {errors[`direcciones[${index}].provincia`] && (
                        <small className="field-error">{errors[`direcciones[${index}].provincia`]}</small>
                      )}
                    </label>

                    <label className="field">
                      <span>Código postal</span>
                      <input
                        value={dir.codigoPostal}
                        onChange={(e) => handleDirChange(index, 'codigoPostal', e.target.value)}
                        placeholder="10127"
                      />
                    </label>

                    <label className="field">
                      <span>País *</span>
                      <input
                        value={dir.pais}
                        onChange={(e) => handleDirChange(index, 'pais', e.target.value)}
                      />
                      {errors[`direcciones[${index}].pais`] && (
                        <small className="field-error">{errors[`direcciones[${index}].pais`]}</small>
                      )}
                    </label>

                    <label className="field field-full">
                      <span>Referencia</span>
                      <input
                        value={dir.referencia}
                        onChange={(e) => handleDirChange(index, 'referencia', e.target.value)}
                        placeholder="Torre empresarial, piso 4"
                      />
                    </label>
                  </div>
                </div>
              ))}
            </div>
          )}

          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={onClose} disabled={saving}>
              Cancelar
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Guardando...' : isEditing ? 'Guardar cambios' : 'Crear cliente'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
