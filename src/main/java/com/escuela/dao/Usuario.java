package com.escuela.dao;

import java.util.Locale;
import java.util.regex.Pattern;

/** Usuario del control escolar. Guarda el hash de la contraseña, nunca texto plano. */
public record Usuario(
        String id,
        String nombre,
        String correo,
        String contrasenaHash,
        Rol rol,
        boolean activo) {

    private static final Pattern CORREO_VALIDO =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public Usuario {
        id = textoRequerido(id, "id");
        nombre = textoRequerido(nombre, "nombre");
        String correoNormalizado = textoRequerido(correo, "correo").toLowerCase(Locale.ROOT);
        if (!CORREO_VALIDO.matcher(correoNormalizado).matches()) {
            throw new IllegalArgumentException("correo inválido: " + correo);
        }
        correo = correoNormalizado;
        contrasenaHash = textoRequerido(contrasenaHash, "contrasenaHash");
        if (rol == null) {
            throw new IllegalArgumentException("rol no puede ser nulo");
        }
    }

    private static String textoRequerido(String valor, String nombre) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(nombre + " no puede estar vacío");
        }
        return valor.trim();
    }

    @Override
    public String toString() {
        return "Usuario[id=" + id
                + ", nombre=" + nombre
                + ", correo=" + correo
                + ", rol=" + rol
                + ", activo=" + activo
                + "]";
    }
}
