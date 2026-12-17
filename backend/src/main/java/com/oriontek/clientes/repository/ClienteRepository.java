package com.oriontek.clientes.repository;

import com.oriontek.clientes.domain.Cliente;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    boolean existsByDocumentoIdentidadIgnoreCase(String documentoIdentidad);

    boolean existsByDocumentoIdentidadIgnoreCaseAndIdNot(String documentoIdentidad, Long id);

    boolean existsByTelefono(String telefono);

    boolean existsByTelefonoAndIdNot(String telefono, Long id);

    @EntityGraph(attributePaths = "direcciones")
    Optional<Cliente> findWithDireccionesById(Long id);

    @Query("""
            SELECT c FROM Cliente c
            WHERE (:search IS NULL OR :search = ''
               OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.apellido) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(CONCAT(c.nombre, ' ', c.apellido)) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.correo) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.documentoIdentidad) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:soloActivos IS NULL OR c.activo = :soloActivos)
            """)
    Page<Cliente> buscarConFiltros(
            @Param("search") String search,
            @Param("soloActivos") Boolean soloActivos,
            Pageable pageable
    );
}
