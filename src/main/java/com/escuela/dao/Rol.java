package com.escuela.dao;

import java.util.Set;

/** Roles del control escolar y permisos asociados. */
public enum Rol {
    ADMINISTRADOR(Set.of(Permiso.values())),
    PROFESOR(Set.of(
            Permiso.GESTIONAR_CALIFICACIONES,
            Permiso.VER_CALIFICACIONES,
            Permiso.VER_CURSOS)),
    ALUMNO(Set.of(
            Permiso.VER_CALIFICACIONES,
            Permiso.VER_CURSOS));

    private final Set<Permiso> permisos;

    Rol(Set<Permiso> permisos) {
        this.permisos = permisos;
    }

    public boolean tienePermiso(Permiso permiso) {
        return permiso != null && permisos.contains(permiso);
    }
}
