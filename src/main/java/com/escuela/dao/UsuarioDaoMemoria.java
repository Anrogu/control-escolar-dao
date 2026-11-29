package com.escuela.dao;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Implementación en memoria de {@link UsuarioDao}. */
public final class UsuarioDaoMemoria implements UsuarioDao {

    private final Map<String, Usuario> porId = new ConcurrentHashMap<>();
    private final Map<String, Usuario> porCorreo = new ConcurrentHashMap<>();

    @Override
    public synchronized Usuario guardar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("usuario no puede ser nulo");
        }
        Usuario anterior = porId.get(usuario.id());
        Usuario duenoDelCorreo = porCorreo.get(usuario.correo());
        if (duenoDelCorreo != null && !duenoDelCorreo.id().equals(usuario.id())) {
            throw new IllegalStateException("correo ya registrado: " + usuario.correo());
        }
        if (anterior != null && !anterior.correo().equals(usuario.correo())) {
            porCorreo.remove(anterior.correo(), anterior);
        }
        porId.put(usuario.id(), usuario);
        porCorreo.put(usuario.correo(), usuario);
        return usuario;
    }

    @Override
    public Optional<Usuario> buscarPorId(String id) {
        return Optional.ofNullable(porId.get(textoRequerido(id, "id")));
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return Optional.ofNullable(porCorreo.get(normalizarCorreo(correo)));
    }

    @Override
    public List<Usuario> listar() {
        return porId.values().stream()
                .sorted(Comparator.comparing(Usuario::id))
                .toList();
    }

    @Override
    public List<Usuario> listarPorRol(Rol rol) {
        if (rol == null) {
            throw new IllegalArgumentException("rol no puede ser nulo");
        }
        return porId.values().stream()
                .filter(usuario -> usuario.rol() == rol)
                .sorted(Comparator.comparing(Usuario::id))
                .toList();
    }

    @Override
    public synchronized boolean eliminar(String id) {
        Usuario eliminado = porId.remove(textoRequerido(id, "id"));
        if (eliminado == null) {
            return false;
        }
        porCorreo.remove(eliminado.correo(), eliminado);
        return true;
    }

    @Override
    public Optional<Usuario> autenticar(String correo, String contrasenaHash) {
        String hash = textoRequerido(contrasenaHash, "contrasenaHash");
        Usuario usuario = porCorreo.get(normalizarCorreo(correo));
        if (usuario == null || !usuario.activo() || !usuario.contrasenaHash().equals(hash)) {
            return Optional.empty();
        }
        return Optional.of(usuario);
    }

    @Override
    public boolean tienePermiso(String id, Permiso permiso) {
        if (permiso == null) {
            throw new IllegalArgumentException("permiso no puede ser nulo");
        }
        Usuario usuario = porId.get(textoRequerido(id, "id"));
        return usuario != null && usuario.activo() && usuario.rol().tienePermiso(permiso);
    }

    private static String normalizarCorreo(String correo) {
        return textoRequerido(correo, "correo").toLowerCase(Locale.ROOT);
    }

    private static String textoRequerido(String valor, String nombre) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(nombre + " no puede estar vacío");
        }
        return valor.trim();
    }
}
