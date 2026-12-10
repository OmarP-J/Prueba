import { useEffect, useState } from 'react';
import {
  TIPOS_DIRECCION,
  emptyDireccion,
  validateDireccionForm,
} from '../utils/formatters.js';

export default function DireccionModal({ open, direccion, isFirstAddress, onClose, onSave }) {
  const isEditing = Boolean(direccion?.id);
  const [form, setForm] = useState(emptyDireccion(false));
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!open) return;
    setErrors({});
    setServerError('');
    if (direccion) {
      setForm({
        tipo: direccion.tipo || 'RESIDENCIAL',
        calle: direccion.calle || '',
        numero: direccion.numero || '',
        sector: direccion.sector || '',
        ciudad: direccion.ciudad || '',
        provincia: direccion.provincia || '',
        codigoPostal: direccion.codigoPostal || '',
        pais: direccion.pais || 'República Dominicana',
        referencia: direccion.referencia || '',
        principal: Boolean(direccion.principal),
      });
    } else {
      setForm(emptyDireccion(Boolean(isFirstAddress)));
    }
  }, [open, direccion, isFirstAddress]);

  if (!open) return null;

  const handleChange = (field, value) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const validationErrors = validateDireccionForm(form);
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setSaving(true);
    setServerError('');
    try {
      await onSave({
        ...form,
        calle: form.calle.trim(),
        numero: form.numero.trim(),
        sector: form.sector.trim(),
        ciudad: form.ciudad.trim(),
        provincia: form.provincia.trim(),
        codigoPostal: form.codigoPostal?.trim() || null,
        pais: form.pais.trim(),
        referencia: form.referencia?.trim() || null,
      });
    } catch (err) {
      setServerError(err.message || 'No se pudo guardar la dirección');
      if (err.fieldErrors && Object.keys(err.fieldErrors).length > 0) {
        setErrors(err.fieldErrors);
      }
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div>
            <h2>{isEditing ? 'Editar dirección' : 'Agregar nueva dirección'}</h2>
            <p className="muted">Asocia una nueva ubicación al cliente seleccionado.</p>
          </div>
          <button type="button" className="btn-icon" onClick={onClose} aria-label="Cerrar">
            ✕
          </button>
        </div>

        {serverError && <div className="alert alert-error">{serverError}</div>}

        <form onSubmit={handleSubmit} className="modal-body">
          <div className="form-grid">
            <label className="field">
              <span>Tipo *</span>
              <select value={form.tipo} onChange={(e) => handleChange('tipo', e.target.value)}>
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
                value={form.calle}
                onChange={(e) => handleChange('calle', e.target.value)}
                placeholder="Av. Abraham Lincoln"
              />
              {errors.calle && <small className="field-error">{errors.calle}</small>}
            </label>

            <label className="field">
              <span>Número *</span>
              <input
                value={form.numero}
                onChange={(e) => handleChange('numero', e.target.value)}
                placeholder="250"
              />
              {errors.numero && <small className="field-error">{errors.numero}</small>}
            </label>

            <label className="field">
              <span>Sector *</span>
              <input
                value={form.sector}
                onChange={(e) => handleChange('sector', e.target.value)}
                placeholder="Piantini"
              />
              {errors.sector && <small className="field-error">{errors.sector}</small>}
            </label>

            <label className="field">
              <span>Ciudad *</span>
              <input
                value={form.ciudad}
                onChange={(e) => handleChange('ciudad', e.target.value)}
                placeholder="Santo Domingo"
              />
              {errors.ciudad && <small className="field-error">{errors.ciudad}</small>}
            </label>

            <label className="field">
              <span>Provincia *</span>
              <input
                value={form.provincia}
                onChange={(e) => handleChange('provincia', e.target.value)}
                placeholder="Distrito Nacional"
              />
              {errors.provincia && <small className="field-error">{errors.provincia}</small>}
            </label>

            <label className="field">
              <span>Código postal</span>
              <input
                value={form.codigoPostal}
                onChange={(e) => handleChange('codigoPostal', e.target.value)}
                placeholder="10127"
              />
            </label>

            <label className="field">
              <span>País *</span>
              <input
                value={form.pais}
                onChange={(e) => handleChange('pais', e.target.value)}
              />
              {errors.pais && <small className="field-error">{errors.pais}</small>}
            </label>

            <label className="field field-full">
              <span>Referencia</span>
              <input
                value={form.referencia}
                onChange={(e) => handleChange('referencia', e.target.value)}
                placeholder="Frente al parque, edificio azul"
              />
            </label>

            <label className="field checkbox-field field-full">
              <input
                type="checkbox"
                checked={form.principal}
                onChange={(e) => handleChange('principal', e.target.checked)}
              />
              <span>Marcar como dirección principal</span>
            </label>
          </div>

          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={onClose} disabled={saving}>
              Cancelar
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Guardando...' : isEditing ? 'Actualizar dirección' : 'Agregar dirección'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
