package com.oriontek.clientes.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad raíz del agregado Cliente.
 * Mantiene la relación 1:N con sus direcciones y encapsula las invariantes de negocio.
 */
@Entity
@Table(
        name = "clientes",
        indexes = {
                @Index(name = "idx_clientes_correo", columnList = "correo"),
                @Index(name = "idx_clientes_documento", columnList = "documento_identidad")
        }
)
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(name = "documento_identidad", nullable = false, unique = true, length = 30)
    private String documentoIdentidad;

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Column(nullable = false, length = 25)
    private String telefono;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("principal DESC, id ASC")
    private List<Direccion> direcciones = new ArrayList<>();

    public Cliente() {
    }

    public Cliente(String nombre, String apellido, String documentoIdentidad, String correo, String telefono) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.documentoIdentidad = documentoIdentidad;
        this.correo = correo;
        this.telefono = telefono;
        this.activo = true;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.fechaCreacion = now;
        this.fechaActualizacion = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    /**
     * Agrega una dirección al cliente asegurando que siempre exista como máximo una dirección principal.
     */
    public void agregarDireccion(Direccion direccion) {
        if (this.direcciones.isEmpty()) {
            direccion.setPrincipal(true);
        } else if (direccion.isPrincipal()) {
            desmarcarOtrasPrincipales(null);
        }
        direccion.setCliente(this);
        this.direcciones.add(direccion);
    }

    /**
     * Marca una dirección existente como principal y desmarca las demás del mismo cliente.
     */
    public void marcarDireccionComoPrincipal(Long direccionId) {
        desmarcarOtrasPrincipales(direccionId);
        for (Direccion dir : this.direcciones) {
            if (dir.getId() != null && dir.getId().equals(direccionId)) {
                dir.setPrincipal(true);
            }
        }
    }

    public void desmarcarOtrasPrincipales(Long direccionIdExcluida) {
        for (Direccion dir : this.direcciones) {
            if (direccionIdExcluida == null || !direccionIdExcluida.equals(dir.getId())) {
                dir.setPrincipal(false);
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public void setDocumentoIdentidad(String documentoIdentidad) {
        this.documentoIdentidad = documentoIdentidad;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public List<Direccion> getDirecciones() {
        return direcciones;
    }

    public void setDirecciones(List<Direccion> direcciones) {
        this.direcciones = direcciones;
    }
}
