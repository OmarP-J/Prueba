package com.oriontek.clientes.repository;

import com.oriontek.clientes.domain.Direccion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DireccionRepository extends JpaRepository<Direccion, Long> {

    List<Direccion> findByClienteIdOrderByPrincipalDescIdAsc(Long clienteId);

    List<Direccion> findByClienteIdInOrderByPrincipalDescIdAsc(List<Long> clienteIds);

    Optional<Direccion> findByIdAndClienteId(Long id, Long clienteId);

    @Query("SELECT COUNT(d) FROM Direccion d WHERE d.cliente.id = :clienteId")
    long countByClienteId(@Param("clienteId") Long clienteId);
}
