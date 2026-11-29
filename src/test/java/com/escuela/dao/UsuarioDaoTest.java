package com.escuela.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UsuarioDaoTest {

    private static Usuario usuario(String id, Rol rol) {
        return new Usuario(id, "Usuario " + id, id.toLowerCase() + "@escuela.mx", "hash-" + id, rol, true);
    }

    // --- Primeros tests, escritos a mano antes de tener implementación ---

    @Test
    void listaVaciaAlIniciar() {
        UsuarioDao dao = new UsuarioDaoMemoria();

        assertTrue(dao.listar().isEmpty());
    }

    @Test
    void guardarYBuscarPorId() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        Usuario alumno = new Usuario("A-1", "Ana", "ana@escuela.mx", "hash-a1", Rol.ALUMNO, true);

        dao.guardar(alumno);

        assertEquals(Optional.of(alumno), dao.buscarPorId("A-1"));
    }

    // --- Persistencia ---

    @Test
    void buscarPorCorreo() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        Usuario profesor = usuario("P-1", Rol.PROFESOR);
        dao.guardar(profesor);

        assertEquals(Optional.of(profesor), dao.buscarPorCorreo("p-1@escuela.mx"));
    }

    @Test
    void buscarPorCorreoIgnoraMayusculasYEspacios() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        Usuario alumno = usuario("A-1", Rol.ALUMNO);
        dao.guardar(alumno);

        assertEquals(Optional.of(alumno), dao.buscarPorCorreo("  A-1@ESCUELA.MX  "));
    }

    @Test
    void buscarPorIdDesconocidoDevuelveVacio() {
        UsuarioDao dao = new UsuarioDaoMemoria();

        assertEquals(Optional.empty(), dao.buscarPorId("NO-EXISTE"));
    }

    @Test
    void buscarPorCorreoDesconocidoDevuelveVacio() {
        UsuarioDao dao = new UsuarioDaoMemoria();

        assertEquals(Optional.empty(), dao.buscarPorCorreo("nadie@escuela.mx"));
    }

    @Test
    void listarOrdenadoPorId() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-2", Rol.ALUMNO));
        dao.guardar(usuario("A-1", Rol.ALUMNO));
        dao.guardar(usuario("P-1", Rol.PROFESOR));

        assertEquals(List.of("A-1", "A-2", "P-1"), dao.listar().stream().map(Usuario::id).toList());
    }

    @Test
    void listarPorRol() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));
        dao.guardar(usuario("P-1", Rol.PROFESOR));
        dao.guardar(usuario("AD-1", Rol.ADMINISTRADOR));

        assertEquals(List.of("A-1"), dao.listarPorRol(Rol.ALUMNO).stream().map(Usuario::id).toList());
    }

    @ParameterizedTest
    @EnumSource(Rol.class)
    void listarPorRolSinUsuariosDevuelveVacio(Rol rol) {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));

        if (rol == Rol.ALUMNO) {
            assertEquals(1, dao.listarPorRol(rol).size());
        } else {
            assertTrue(dao.listarPorRol(rol).isEmpty());
        }
    }

    @Test
    void listasDevueltasSonInmutables() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));

        assertThrows(UnsupportedOperationException.class, () -> dao.listar().clear());
        assertThrows(UnsupportedOperationException.class, () -> dao.listarPorRol(Rol.ALUMNO).clear());
    }

    @Test
    void eliminarUsuario() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));

        assertTrue(dao.eliminar("A-1"));
        assertFalse(dao.eliminar("A-1"));
        assertEquals(Optional.empty(), dao.buscarPorCorreo("a-1@escuela.mx"));
    }

    @Test
    void guardarActualizaUsuarioExistente() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));
        Usuario actualizado = new Usuario(
                "A-1", "Ana Actualizada", "ana.nueva@escuela.mx", "hash-nuevo", Rol.ALUMNO, true);

        dao.guardar(actualizado);

        assertEquals(Optional.of(actualizado), dao.buscarPorId("A-1"));
        assertEquals(Optional.empty(), dao.buscarPorCorreo("a-1@escuela.mx"));
        assertEquals(Optional.of(actualizado), dao.autenticar("ANA.NUEVA@ESCUELA.MX", "hash-nuevo"));
        assertEquals(1, dao.listar().size());
    }

    @Test
    void correoDuplicadoSeRechaza() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));
        Usuario otro = new Usuario("A-2", "Otro", "a-1@escuela.mx", "hash", Rol.ALUMNO, true);

        assertThrows(IllegalStateException.class, () -> dao.guardar(otro));
    }

    @Test
    void actualizarACorreoAjenoSeRechaza() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));
        dao.guardar(usuario("A-2", Rol.ALUMNO));
        Usuario conflicto = new Usuario("A-1", "Ana", "a-2@escuela.mx", "hash", Rol.ALUMNO, true);

        assertThrows(IllegalStateException.class, () -> dao.guardar(conflicto));
        assertEquals(Optional.of(usuario("A-1", Rol.ALUMNO)), dao.buscarPorId("A-1"));
    }

    // --- Autenticación ---

    @Test
    void autenticarConCorreoEnMayusculas() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        Usuario admin = usuario("AD-1", Rol.ADMINISTRADOR);
        dao.guardar(admin);

        assertEquals(Optional.of(admin), dao.autenticar("AD-1@ESCUELA.MX", "hash-AD-1"));
    }

    @Test
    void autenticarRechazaContrasenaIncorrecta() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));

        assertEquals(Optional.empty(), dao.autenticar("a-1@escuela.mx", "incorrecta"));
    }

    @Test
    void autenticarRechazaCorreoDesconocido() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));

        assertEquals(Optional.empty(), dao.autenticar("nadie@escuela.mx", "hash-A-1"));
    }

    @Test
    void autenticarRechazaUsuarioInactivo() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        Usuario inactivo = new Usuario("A-1", "Ana", "a-1@escuela.mx", "hash-A-1", Rol.ALUMNO, false);
        dao.guardar(inactivo);

        assertEquals(Optional.empty(), dao.autenticar("a-1@escuela.mx", "hash-A-1"));
    }

    // --- Permisos ---

    @Test
    void profesorPuedeGestionarCalificacionesPeroNoUsuarios() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("P-1", Rol.PROFESOR));

        assertTrue(dao.tienePermiso("P-1", Permiso.GESTIONAR_CALIFICACIONES));
        assertFalse(dao.tienePermiso("P-1", Permiso.GESTIONAR_USUARIOS));
    }

    @Test
    void alumnoNoPuedeGestionarCalificaciones() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(usuario("A-1", Rol.ALUMNO));

        assertFalse(dao.tienePermiso("A-1", Permiso.GESTIONAR_CALIFICACIONES));
    }

    @ParameterizedTest(name = "{0} tiene {1} = {2}")
    @MethodSource("matrizDePermisos")
    void matrizDePermisos(Rol rol, Permiso permiso, boolean esperado) {
        UsuarioDao dao = new UsuarioDaoMemoria();
        String id = rol.name().substring(0, 2) + "-1";
        dao.guardar(usuario(id, rol));

        assertEquals(esperado, dao.tienePermiso(id, permiso));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> matrizDePermisos() {
        return Stream.of(
                arguments(Rol.ADMINISTRADOR, Permiso.GESTIONAR_USUARIOS, true),
                arguments(Rol.ADMINISTRADOR, Permiso.GESTIONAR_CURSOS, true),
                arguments(Rol.ADMINISTRADOR, Permiso.GESTIONAR_CALIFICACIONES, true),
                arguments(Rol.ADMINISTRADOR, Permiso.VER_CALIFICACIONES, true),
                arguments(Rol.ADMINISTRADOR, Permiso.VER_CURSOS, true),
                arguments(Rol.PROFESOR, Permiso.GESTIONAR_USUARIOS, false),
                arguments(Rol.PROFESOR, Permiso.GESTIONAR_CURSOS, false),
                arguments(Rol.PROFESOR, Permiso.GESTIONAR_CALIFICACIONES, true),
                arguments(Rol.PROFESOR, Permiso.VER_CALIFICACIONES, true),
                arguments(Rol.PROFESOR, Permiso.VER_CURSOS, true),
                arguments(Rol.ALUMNO, Permiso.GESTIONAR_USUARIOS, false),
                arguments(Rol.ALUMNO, Permiso.GESTIONAR_CURSOS, false),
                arguments(Rol.ALUMNO, Permiso.GESTIONAR_CALIFICACIONES, false),
                arguments(Rol.ALUMNO, Permiso.VER_CALIFICACIONES, true),
                arguments(Rol.ALUMNO, Permiso.VER_CURSOS, true));
    }

    @Test
    void usuarioDesconocidoNoTienePermisos() {
        UsuarioDao dao = new UsuarioDaoMemoria();

        assertFalse(dao.tienePermiso("NO-EXISTE", Permiso.VER_CURSOS));
    }

    @Test
    void usuarioInactivoNoTienePermisos() {
        UsuarioDao dao = new UsuarioDaoMemoria();
        dao.guardar(new Usuario("AD-1", "Admin", "ad-1@escuela.mx", "hash", Rol.ADMINISTRADOR, false));

        assertFalse(dao.tienePermiso("AD-1", Permiso.GESTIONAR_USUARIOS));
    }

    // --- Errores y validación ---

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "ana", "ana@", "@escuela.mx", "ana@escuela", "a b@escuela.mx"})
    void correoInvalidoSeRechaza(String correo) {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("A-1", "Ana", correo, "hash", Rol.ALUMNO, true));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void camposObligatoriosNoAceptanBlancos(String valor) {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario(valor, "Ana", "ana@escuela.mx", "hash", Rol.ALUMNO, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("A-1", valor, "ana@escuela.mx", "hash", Rol.ALUMNO, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("A-1", "Ana", "ana@escuela.mx", valor, Rol.ALUMNO, true));
    }

    @Test
    void rolNuloSeRechaza() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("A-1", "Ana", "ana@escuela.mx", "hash", null, true));
    }

    @Test
    void rolConPermisoNuloDevuelveFalse() {
        assertFalse(Rol.ALUMNO.tienePermiso(null));
    }

    @Test
    void camposDeTextoSeRecortan() {
        Usuario usuario = new Usuario("  A-1  ", "  Ana  ", " ana@escuela.mx ", "  hash  ", Rol.ALUMNO, true);

        assertEquals("A-1", usuario.id());
        assertEquals("Ana", usuario.nombre());
        assertEquals("ana@escuela.mx", usuario.correo());
        assertEquals("hash", usuario.contrasenaHash());
    }

    @Test
    void correoSeNormalizaAlGuardarElUsuario() {
        Usuario usuario = new Usuario("A-1", "Ana", "  ANA@Escuela.MX  ", "hash", Rol.ALUMNO, true);

        assertEquals("ana@escuela.mx", usuario.correo());
    }

    @Test
    void toStringNoRevelaLaContrasena() {
        Usuario usuario = new Usuario("A-1", "Ana", "ana@escuela.mx", "hash-secreto", Rol.ALUMNO, true);

        assertFalse(usuario.toString().contains("hash-secreto"));
    }

    @Test
    void argumentosNulosSeRechazan() {
        UsuarioDao dao = new UsuarioDaoMemoria();

        assertThrows(IllegalArgumentException.class, () -> dao.guardar(null));
        assertThrows(IllegalArgumentException.class, () -> dao.buscarPorId(null));
        assertThrows(IllegalArgumentException.class, () -> dao.buscarPorCorreo(null));
        assertThrows(IllegalArgumentException.class, () -> dao.eliminar(null));
        assertThrows(IllegalArgumentException.class, () -> dao.autenticar(null, "hash"));
        assertThrows(IllegalArgumentException.class, () -> dao.autenticar("a@escuela.mx", null));
        assertThrows(IllegalArgumentException.class, () -> dao.listarPorRol(null));
        assertThrows(IllegalArgumentException.class, () -> dao.tienePermiso("A-1", null));
        assertThrows(IllegalArgumentException.class, () -> dao.tienePermiso(null, Permiso.VER_CURSOS));
    }
}
