package com.escuela.dao;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a usuarios del control escolar.
 *
 * <p>Argumentos nulos o en blanco producen {@link IllegalArgumentException}. Un correo ya
 * asignado a otro {@code id} produce {@link IllegalStateException}. Las búsquedas sin
 * resultados devuelven {@link Optional#empty()} o {@code false}; nunca {@code null}.
 */
public interface UsuarioDao {

    /** Inserta o reemplaza (por {@code id}) un usuario y lo devuelve. */
    Usuario guardar(Usuario usuario);

    Optional<Usuario> buscarPorId(String id);

    /** La búsqueda ignora mayúsculas y espacios alrededor. */
    Optional<Usuario> buscarPorCorreo(String correo);

    /** Lista inmutable ordenada por {@code id}. */
    List<Usuario> listar();

    /** Lista inmutable ordenada por {@code id}. */
    List<Usuario> listarPorRol(Rol rol);

    /** Devuelve {@code true} sólo si existía un usuario con ese {@code id}. */
    boolean eliminar(String id);

    /** Sólo usuarios activos con el hash correcto. */
    Optional<Usuario> autenticar(String correo, String contrasenaHash);

    /** Sólo usuarios activos cuyo rol incluye el permiso. */
    boolean tienePermiso(String id, Permiso permiso);
}
