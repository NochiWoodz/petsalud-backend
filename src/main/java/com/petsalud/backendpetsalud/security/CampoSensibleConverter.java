package com.petsalud.backendpetsalud.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cifra campos sensibles en reposo con AES-256-GCM (confidencialidad + integridad).
 * <p>
 * Formato almacenado: Base64( IV de 12 bytes || texto cifrado + tag de 128 bits ).
 * Se genera un IV aleatorio por cada escritura, por lo que el mismo diagnostico
 * produce textos cifrados distintos. Hibernate usa este bean gracias al
 * SpringBeanContainer que Spring Boot configura automaticamente.
 * <p>
 * Responde al requisito de resguardar especialmente la informacion medica sensible
 * (Ley 19.628 / Ley 21.719 de Proteccion de Datos Personales).
 */
@Component
@Converter
public class CampoSensibleConverter implements AttributeConverter<String, String> {

    private static final String ALGORITMO = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKey clave;
    private final SecureRandom random = new SecureRandom();

    public CampoSensibleConverter(@Value("${petsalud.security.crypto.key}") String claveBase64) {
        byte[] bytes = Base64.getDecoder().decode(claveBase64);
        if (bytes.length != 32) {
            throw new IllegalStateException("La clave de cifrado debe ser de 256 bits (32 bytes en Base64)");
        }
        this.clave = new SecretKeySpec(bytes, "AES");
    }

    @Override
    public String convertToDatabaseColumn(String textoPlano) {
        if (textoPlano == null) {
            return null;
        }
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, clave, new GCMParameterSpec(TAG_BITS, iv));
            byte[] cifrado = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
            byte[] salida = ByteBuffer.allocate(iv.length + cifrado.length).put(iv).put(cifrado).array();
            return Base64.getEncoder().encodeToString(salida);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No fue posible cifrar el dato sensible", e);
        }
    }

    @Override
    public String convertToEntityAttribute(String valorBd) {
        if (valorBd == null) {
            return null;
        }
        try {
            byte[] entrada = Base64.getDecoder().decode(valorBd);
            ByteBuffer buffer = ByteBuffer.wrap(entrada);
            byte[] iv = new byte[IV_BYTES];
            buffer.get(iv);
            byte[] cifrado = new byte[buffer.remaining()];
            buffer.get(cifrado);
            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.DECRYPT_MODE, clave, new GCMParameterSpec(TAG_BITS, iv));
            return new String(cipher.doFinal(cifrado), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException | java.nio.BufferUnderflowException e) {
            // Dato alterado o clave incorrecta: GCM detecta la manipulacion y no se devuelve basura
            throw new IllegalStateException("No fue posible descifrar el dato sensible", e);
        }
    }
}
