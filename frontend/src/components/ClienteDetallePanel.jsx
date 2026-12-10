import { TIPO_DIRECCION_LABELS, formatDireccionLinea } from '../utils/formatters.js';

export default function ClienteDetallePanel({
  cliente,
  loading,
  onEditCliente,
  onDeleteCliente,
  onAddDireccion,
  onEditDireccion,
  onDeleteDireccion,
  onMarcarPrincipal,
}) {
  if (loading) {
    return (
      <section className="panel detail-panel">
        <div className="empty-state">Cargando detalle del cliente...</div>
      </section>
    );
  }

  if (!cliente) {
    return (
      <section className="panel detail-panel">
        <div className="empty-state">
          <h3>Selecciona un cliente</h3>
          <p className="muted">
            Elige un cliente del listado para consultar su información y administrar sus N
            direcciones.
          </p>
        </div>
      </section>
    );
  }

  return (
    <section className="panel detail-panel">
      <div className="detail-header">
        <div>
          <div className="title-row">
            <h2>
              {cliente.nombre} {cliente.apellido}
            </h2>
            <span className={`badge ${cliente.activo ? 'badge-success' : 'badge-neutral'}`}>
              {cliente.activo ? 'Activo' : 'Inactivo'}
            </span>
          </div>
          <p className="muted">ID #{cliente.id} · Documento: {cliente.documentoIdentidad}</p>
        </div>
        <div className="row-actions">
          <button type="button" className="btn btn-secondary btn-sm" onClick={() => onEditCliente(cliente)}>
            Editar cliente
          </button>
          <button type="button" className="btn btn-danger-ghost btn-sm" onClick={() => onDeleteCliente(cliente)}>
            Eliminar
          </button>
        </div>
      </div>

      <div className="info-grid">
        <div className="info-box">
          <span className="info-label">Correo electrónico</span>
          <strong>{cliente.correo}</strong>
        </div>
        <div className="info-box">
          <span className="info-label">Teléfono</span>
          <strong>{cliente.telefono}</strong>
        </div>
        <div className="info-box">
          <span className="info-label">Total de direcciones</span>
          <strong>{cliente.direcciones?.length || 0}</strong>
        </div>
      </div>

      <div className="addresses-section">
        <div className="section-header">
          <div>
            <h3>Direcciones registradas ({cliente.direcciones?.length || 0})</h3>
            <p className="muted">Cada cliente puede tener múltiples direcciones y una principal.</p>
          </div>
          <button type="button" className="btn btn-primary btn-sm" onClick={onAddDireccion}>
            + Nueva dirección
          </button>
        </div>

        {!cliente.direcciones || cliente.direcciones.length === 0 ? (
          <div className="empty-state compact">
            <p>Este cliente aún no tiene direcciones asociadas.</p>
            <button type="button" className="btn btn-secondary btn-sm" onClick={onAddDireccion}>
              Agregar primera dirección
            </button>
          </div>
        ) : (
          <div className="address-list">
            {cliente.direcciones.map((dir) => (
              <article
                key={dir.id}
                className={`address-card ${dir.principal ? 'address-card-principal' : ''}`}
              >
                <div className="address-card-top">
                  <div className="badge-group">
                    <span className="badge badge-info">
                      {TIPO_DIRECCION_LABELS[dir.tipo] || dir.tipo}
                    </span>
                    {dir.principal && <span className="badge badge-primary">★ Principal</span>}
                  </div>

                  <div className="row-actions">
                    {!dir.principal && (
                      <button
                        type="button"
                        className="btn btn-ghost btn-sm"
                        onClick={() => onMarcarPrincipal(dir.id)}
                      >
                        Marcar principal
                      </button>
                    )}
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      onClick={() => onEditDireccion(dir)}
                    >
                      Editar
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger-ghost btn-sm"
                      onClick={() => onDeleteDireccion(dir)}
                    >
                      Eliminar
                    </button>
                  </div>
                </div>

                <p className="address-main">{formatDireccionLinea(dir)}</p>
                <p className="address-meta">
                  {dir.pais}
                  {dir.codigoPostal ? ` · CP ${dir.codigoPostal}` : ''}
                  {dir.referencia ? ` · Ref: ${dir.referencia}` : ''}
                </p>
              </article>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}
