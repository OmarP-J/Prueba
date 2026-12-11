package com.oriontek.clientes.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClienteDomainTest {

    @Test
    void primeraDireccionAgregadaSeMarcaAutomaticamenteComoPrincipal() {
        Cliente cliente = new Cliente("Ana", "Gómez", "001-1234567-8", "ana@oriontek.do", "809-555-0101");
        Direccion primera = new Direccion();
        primera.setCalle("Av. Winston Churchill");
        primera.setNumero("100");
        primera.setSector("Piantini");
        primera.setCiudad("Santo Domingo");
        primera.setProvincia("Distrito Nacional");
        primera.setPrincipal(false);

        cliente.agregarDireccion(primera);

        assertThat(cliente.getDirecciones()).hasSize(1);
        assertThat(primera.isPrincipal()).isTrue();
        assertThat(primera.getCliente()).isSameAs(cliente);
    }

    @Test
    void agregarNuevaDireccionPrincipalDesmarcaLaAnterior() {
        Cliente cliente = new Cliente("Ana", "Gómez", "001-1234567-8", "ana@oriontek.do", "809-555-0101");
        Direccion d1 = crearDireccion(1L, false);
        Direccion d2 = crearDireccion(2L, true);

        cliente.agregarDireccion(d1);
        cliente.agregarDireccion(d2);

        assertThat(d1.isPrincipal()).isFalse();
        assertThat(d2.isPrincipal()).isTrue();
    }

    @Test
    void marcarDireccionComoPrincipalActualizaSoloLaElegida() {
        Cliente cliente = new Cliente("Luis", "Pérez", "001-9876543-2", "luis@oriontek.do", "809-555-0202");
        Direccion d1 = crearDireccion(10L, true);
        Direccion d2 = crearDireccion(20L, false);
        Direccion d3 = crearDireccion(30L, false);

        cliente.agregarDireccion(d1);
        cliente.agregarDireccion(d2);
        cliente.agregarDireccion(d3);

        cliente.marcarDireccionComoPrincipal(30L);

        assertThat(d1.isPrincipal()).isFalse();
        assertThat(d2.isPrincipal()).isFalse();
        assertThat(d3.isPrincipal()).isTrue();
    }

    @Test
    void marcarDireccionInexistenteComoPrincipalLanzaExcepcion() {
        Cliente cliente = new Cliente("Luis", "Pérez", "001-9876543-2", "luis@oriontek.do", "809-555-0202");
        Direccion d1 = crearDireccion(10L, true);
        cliente.agregarDireccion(d1);

        assertThatThrownBy(() -> cliente.marcarDireccionComoPrincipal(999L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Direccion crearDireccion(Long id, boolean principal) {
        Direccion d = new Direccion();
        d.setId(id);
        d.setCalle("Calle " + id);
        d.setNumero("10");
        d.setSector("Naco");
        d.setCiudad("Santo Domingo");
        d.setProvincia("Distrito Nacional");
        d.setPrincipal(principal);
        return d;
    }
}
