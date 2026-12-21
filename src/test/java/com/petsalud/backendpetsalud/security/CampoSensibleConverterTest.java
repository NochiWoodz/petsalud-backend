package com.petsalud.backendpetsalud.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CampoSensibleConverterTest {

    private static final String CLAVE = "Hp406OZy/nAb4JjETVrnVtXHg02BVLUqnlddRGYc9As=";
    private final CampoSensibleConverter converter = new CampoSensibleConverter(CLAVE);

    @Test
    @DisplayName("Cifra y descifra un diagnostico sin perder informacion (incluye tildes)")
    void cifraYDescifra() {
        String diagnostico = "Insuficiencia renal crónica estadio 2";

        String cifrado = converter.convertToDatabaseColumn(diagnostico);

        assertThat(cifrado).isNotEqualTo(diagnostico).doesNotContain("renal");
        assertThat(converter.convertToEntityAttribute(cifrado)).isEqualTo(diagnostico);
    }

    @Test
    @DisplayName("El mismo texto produce cifrados distintos (IV aleatorio por escritura)")
    void ivAleatorio() {
        assertThat(converter.convertToDatabaseColumn("Paciente sano"))
                .isNotEqualTo(converter.convertToDatabaseColumn("Paciente sano"));
    }

    @Test
    @DisplayName("Los valores nulos se mantienen nulos")
    void nulos() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    @DisplayName("GCM detecta un dato manipulado en la base de datos")
    void detectaManipulacion() {
        byte[] bytes = Base64.getDecoder().decode(converter.convertToDatabaseColumn("Tratamiento: amoxicilina"));
        bytes[bytes.length - 1] ^= 0x01;
        String manipulado = Base64.getEncoder().encodeToString(bytes);

        assertThatThrownBy(() -> converter.convertToEntityAttribute(manipulado))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Otra clave no puede descifrar los datos")
    void otraClaveNoDescifra() {
        CampoSensibleConverter otro = new CampoSensibleConverter("gPqhcRYSChH4BeahFkkDIiH8ByIrjc09eQA0CWjq3Uw=");
        String cifrado = converter.convertToDatabaseColumn("Dato clinico");

        assertThatThrownBy(() -> otro.convertToEntityAttribute(cifrado)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Exige una clave AES de 256 bits")
    void exigeClave256() {
        assertThatThrownBy(() -> new CampoSensibleConverter("c2hvcnQ=")).isInstanceOf(IllegalStateException.class);
    }
}
