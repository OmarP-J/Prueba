import { useCallback, useEffect, useState } from 'react';
import {
  actualizarCliente,
  actualizarDireccion,
  agregarDireccion,
  crearCliente,
  eliminarCliente,
  eliminarDireccion,
  listarClientes,
  marcarDireccionPrincipal,
  obtenerCliente,
} from './api/clientesApi.js';
import ClienteDetallePanel from './components/ClienteDetallePanel.jsx';
import ClienteModal from './components/ClienteModal.jsx';
import ConfirmModal from './components/ConfirmModal.jsx';
import DireccionModal from './components/DireccionModal.jsx';

export default function App() {
  const [clientesPage, setClientesPage] = useState({
    content: [],
    page: 0,
    size: 8,
    totalElements: 0,
    totalPages: 0,
    last: true,
  });
  const [searchInput, setSearchInput] = useState('');
  const [searchTerm, setSearchTerm] = useState('');
  const [soloActivos, setSoloActivos] = useState('');
  const [page, setPage] = useState(0);

  const [selectedId, setSelectedId] = useState(null);
  const [selectedCliente, setSelectedCliente] = useState(null);
  const [loadingList, setLoadingList] = useState(false);
  const [loadingDetail, setLoadingDetail] = useState(false);
  const [bannerError, setBannerError] = useState('');
  const [toast, setToast] = useState('');

  const [clienteModalState, setClienteModalState] = useState({ open: false, cliente: null });
  const [direccionModalState, setDireccionModalState] = useState({ open: false, direccion: null });
  const [confirmState, setConfirmState] = useState({ open: false, type: null, item: null, loading: false });

  const showToast = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(''), 3200);
  };

  const fetchClientes = useCallback(async () => {
    setLoadingList(true);
    setBannerError('');
    try {
      const data = await listarClientes({
        search: searchTerm,
        soloActivos,
        page,
        size: 8,
      });
      setClientesPage(data);
      if (data.content.length > 0 && !selectedId) {
        setSelectedId(data.content[0].id);
      }
    } catch (err) {
      setBannerError(err.message || 'No se pudo cargar la lista de clientes');
    } finally {
      setLoadingList(false);
    }
  }, [searchTerm, soloActivos, page, selectedId]);

  const fetchDetalle = useCallback(async (clienteId) => {
    if (!clienteId) {
      setSelectedCliente(null);
      return;
    }
    setLoadingDetail(true);
    try {
      const detalle = await obtenerCliente(clienteId);
      setSelectedCliente(detalle);
    } catch (err) {
      setSelectedCliente(null);
      setBannerError(err.message || 'No se pudo cargar el detalle del cliente');
    } finally {
      setLoadingDetail(false);
    }
  }, []);

  useEffect(() => {
    fetchClientes();
  }, [fetchClientes]);

  useEffect(() => {
    fetchDetalle(selectedId);
  }, [selectedId, fetchDetalle]);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    setPage(0);
    setSearchTerm(searchInput);
  };

  const handleSaveCliente = async (payload) => {
    if (clienteModalState.cliente?.id) {
      const updated = await actualizarCliente(clienteModalState.cliente.id, payload);
      setSelectedCliente(updated);
      showToast('Cliente actualizado correctamente.');
    } else {
      const created = await crearCliente(payload);
      setSelectedId(created.id);
      setSelectedCliente(created);
      showToast('Cliente registrado correctamente.');
    }
    setClienteModalState({ open: false, cliente: null });
    await fetchClientes();
  };

  const handleDeleteCliente = (cliente) => {
    setConfirmState({ open: true, type: 'cliente', item: cliente, loading: false });
  };

  const handleSaveDireccion = async (payload) => {
    if (!selectedCliente) return;
    if (direccionModalState.direccion?.id) {
      await actualizarDireccion(selectedCliente.id, direccionModalState.direccion.id, payload);
      showToast('Dirección actualizada.');
    } else {
      await agregarDireccion(selectedCliente.id, payload);
      showToast('Dirección agregada.');
    }
    setDireccionModalState({ open: false, direccion: null });
    await Promise.all([fetchDetalle(selectedCliente.id), fetchClientes()]);
  };

  const handleMarcarPrincipal = async (direccionId) => {
    if (!selectedCliente) return;
    try {
      await marcarDireccionPrincipal(selectedCliente.id, direccionId);
      showToast('Dirección principal actualizada.');
      await Promise.all([fetchDetalle(selectedCliente.id), fetchClientes()]);
    } catch (err) {
      setBannerError(err.message || 'No se pudo actualizar la dirección principal');
    }
  };

  const handleDeleteDireccion = (dir) => {
    setConfirmState({ open: true, type: 'direccion', item: dir, loading: false });
  };

  const handleConfirmDelete = async () => {
    if (!confirmState.item) return;
    setConfirmState((prev) => ({ ...prev, loading: true }));
    try {
      if (confirmState.type === 'cliente') {
        await eliminarCliente(confirmState.item.id);
        showToast('Cliente eliminado.');
        setSelectedId(null);
        setSelectedCliente(null);
        await fetchClientes();
      } else if (confirmState.type === 'direccion' && selectedCliente) {
        await eliminarDireccion(selectedCliente.id, confirmState.item.id);
        showToast('Dirección eliminada.');
        await Promise.all([fetchDetalle(selectedCliente.id), fetchClientes()]);
      }
      setConfirmState({ open: false, type: null, item: null, loading: false });
    } catch (err) {
      setBannerError(err.message || 'No se pudo completar la eliminación');
      setConfirmState({ open: false, type: null, item: null, loading: false });
    }
  };

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div>
            <span className="brand-eyebrow">OrionTek · Gestión Empresarial</span>
            <h1>Control de Clientes y Múltiples Direcciones</h1>
          </div>
          <div className="topbar-actions">
            <a
              className="btn btn-secondary"
              href="/swagger-ui.html"
              target="_blank"
              rel="noreferrer"
            >
              API Docs
            </a>
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setClienteModalState({ open: true, cliente: null })}
            >
              + Nuevo cliente
            </button>
          </div>
        </div>
      </header>

      <main className="main-content">
        {bannerError && (
          <div className="alert alert-error">
            <span>{bannerError}</span>
            <button type="button" className="btn-icon" onClick={() => setBannerError('')}>
              ✕
            </button>
          </div>
        )}
        {toast && <div className="toast">{toast}</div>}

        <div className="workspace-grid">
          <section className="panel list-panel">
            <form onSubmit={handleSearchSubmit} className="filters-bar">
              <input
                type="search"
                value={searchInput}
                onChange={(e) => setSearchInput(e.target.value)}
                placeholder="Buscar por nombre, correo o cédula..."
              />
              <select
                value={soloActivos}
                onChange={(e) => {
                  setPage(0);
                  setSoloActivos(e.target.value);
                }}
              >
                <option value="">Todos</option>
                <option value="true">Activos</option>
                <option value="false">Inactivos</option>
              </select>
              <button type="submit" className="btn btn-secondary">
                Buscar
              </button>
            </form>

            <div className="list-meta">
              <span>{clientesPage.totalElements} clientes encontrados</span>
              {searchTerm && (
                <button
                  type="button"
                  className="btn-link"
                  onClick={() => {
                    setSearchInput('');
                    setSearchTerm('');
                    setPage(0);
                  }}
                >
                  Limpiar filtro
                </button>
              )}
            </div>

            {loadingList ? (
              <div className="empty-state compact">Cargando clientes...</div>
            ) : clientesPage.content.length === 0 ? (
              <div className="empty-state compact">
                <p>No hay clientes que coincidan con la búsqueda.</p>
              </div>
            ) : (
              <ul className="client-list">
                {clientesPage.content.map((c) => (
                  <li
                    key={c.id}
                    className={`client-item ${selectedId === c.id ? 'client-item-active' : ''}`}
                    onClick={() => setSelectedId(c.id)}
                  >
                    <div className="client-item-top">
                      <strong>
                        {c.nombre} {c.apellido}
                      </strong>
                      <span className="badge badge-info">{c.totalDirecciones} dir.</span>
                    </div>
                    <p className="client-item-sub">{c.correo}</p>
                    <p className="client-item-sub">
                      {c.direccionPrincipalResumen || 'Sin dirección principal'}
                    </p>
                  </li>
                ))}
              </ul>
            )}

            {clientesPage.totalPages > 1 && (
              <div className="pagination">
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={page === 0}
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                >
                  Anterior
                </button>
                <span className="muted">
                  Página {clientesPage.page + 1} de {clientesPage.totalPages}
                </span>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  disabled={clientesPage.last}
                  onClick={() => setPage((p) => p + 1)}
                >
                  Siguiente
                </button>
              </div>
            )}
          </section>

          <ClienteDetallePanel
            cliente={selectedCliente}
            loading={loadingDetail}
            onEditCliente={(cli) => setClienteModalState({ open: true, cliente: cli })}
            onDeleteCliente={handleDeleteCliente}
            onAddDireccion={() => setDireccionModalState({ open: true, direccion: null })}
            onEditDireccion={(dir) => setDireccionModalState({ open: true, direccion: dir })}
            onDeleteDireccion={handleDeleteDireccion}
            onMarcarPrincipal={handleMarcarPrincipal}
          />
        </div>
      </main>

      <ClienteModal
        open={clienteModalState.open}
        cliente={clienteModalState.cliente}
        onClose={() => setClienteModalState({ open: false, cliente: null })}
        onSave={handleSaveCliente}
      />

      <DireccionModal
        open={direccionModalState.open}
        direccion={direccionModalState.direccion}
        isFirstAddress={(selectedCliente?.direcciones?.length || 0) === 0}
        onClose={() => setDireccionModalState({ open: false, direccion: null })}
        onSave={handleSaveDireccion}
      />

      <ConfirmModal
        open={confirmState.open}
        title={confirmState.type === 'cliente' ? 'Eliminar cliente' : 'Eliminar dirección'}
        message={
          confirmState.type === 'cliente' && confirmState.item
            ? `¿Seguro que deseas eliminar a ${confirmState.item.nombre} ${confirmState.item.apellido} y todas sus direcciones?`
            : confirmState.item
              ? `¿Seguro que deseas eliminar la dirección "${confirmState.item.calle} #${confirmState.item.numero}"?`
              : ''
        }
        confirmLabel="Eliminar"
        loading={confirmState.loading}
        onCancel={() => setConfirmState({ open: false, type: null, item: null, loading: false })}
        onConfirm={handleConfirmDelete}
      />
    </div>
  );
}
