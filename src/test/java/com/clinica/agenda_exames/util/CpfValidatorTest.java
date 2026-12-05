package com.clinica.agenda_exames.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfValidatorTest {

    @Test
    void deveRemoverMascaraDoCpf() {
        String resultado = CpfValidator.limpar("905.127.386-02");
        assertEquals("90512738602", resultado);
    }

    @Test
    void deveAceitarCpfValido() {
        assertTrue(CpfValidator.isValido("52998224725"));
        assertTrue(CpfValidator.isValido("90512738602"));
    }

    @Test
    void deveRecusarCpfComDigitoVerificadorInvalido() {
        assertFalse(CpfValidator.isValido("52998224726"));
    }

    @Test
    void deveRecusarCpfComTodosOsDigitosIguais() {
        assertFalse(CpfValidator.isValido("11111111111"));
    }

    @Test
    void deveRecusarCpfComMenosDeOnzeDigitos() {
        assertFalse(CpfValidator.isValido("123456789"));
    }
}