package com.inventi.inventidemo.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SenhaUtilTest {

    @Test
    void senhaCorretaConfereComOHash() {
        String hash = SenhaUtil.gerarHash("minha-senha-123");
        assertTrue(SenhaUtil.confere("minha-senha-123", hash));
    }

    @Test
    void senhaErradaNaoConfere() {
        String hash = SenhaUtil.gerarHash("minha-senha-123");
        assertFalse(SenhaUtil.confere("outra-senha", hash));
    }

    @Test
    void mesmaSenhaGeraHashesDiferentes() {
        // o salt aleatório muda o resultado a cada chamada
        assertNotEquals(SenhaUtil.gerarHash("igual"), SenhaUtil.gerarHash("igual"));
    }

    @Test
    void hashTemOFormatoIteracoesSaltHash() {
        String[] partes = SenhaUtil.gerarHash("qualquer").split(":");
        assertEquals(3, partes.length);
        assertTrue(Integer.parseInt(partes[0]) >= 100_000);
    }

    @Test
    void valoresInvalidosNaoConferem() {
        assertFalse(SenhaUtil.confere(null, "120000:abc:def"));
        assertFalse(SenhaUtil.confere("x", null));
        assertFalse(SenhaUtil.confere("x", "isso-nao-e-um-hash"));
        assertFalse(SenhaUtil.confere("x", "120000:@@@:@@@"));
    }
}