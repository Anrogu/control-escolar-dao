# Contrato de `UsuarioDao` (control escolar)

Sólo describe lo que un llamador puede observar. No describe la implementación.
Los tests son la forma ejecutable de este contrato.

## Tipos públicos

- `Rol`: `ADMINISTRADOR`, `PROFESOR`, `ALUMNO`.
- `Permiso`: `GESTIONAR_USUARIOS`, `GESTIONAR_CURSOS`, `GESTIONAR_CALIFICACIONES`,
  `VER_CALIFICACIONES`, `VER_CURSOS`.
- `Usuario(id, nombre, correo, contrasenaHash, rol, activo)`:
  - Ningún campo de texto puede ser nulo ni estar en blanco; los espacios sobrantes se recortan.
  - `correo` debe tener forma `algo@dominio.tld` y se normaliza a minúsculas.
  - `rol` no puede ser nulo.
  - `activo` indica si el usuario puede autenticarse y ejercer permisos.
  - `toString()` nunca incluye `contrasenaHash`.

## Promesas

1. **Persistencia**
   - `guardar(usuario)` inserta o reemplaza (por `id`) un usuario. No pueden existir dos
     usuarios con el mismo `correo`.
   - `buscarPorId`, `buscarPorCorreo` y `autenticar` devuelven `Optional`; ausencia nunca es
     `null` ni excepción.
   - `listar()` y `listarPorRol(rol)` devuelven listas inmutables ordenadas por `id`.
   - `eliminar(id)` devuelve `true` sólo si borró algo.

2. **Acceso**
   - `autenticar(correo, contrasenaHash)` devuelve el usuario **sólo** si el correo existe,
     el hash coincide y el usuario está activo. El correo se compara sin importar mayúsculas.
   - `tienePermiso(id, permiso)` devuelve `true` **sólo** si el usuario existe, está activo y su
     rol incluye ese permiso.

   | Permiso                    | ADMINISTRADOR | PROFESOR | ALUMNO |
   | -------------------------- | :-----------: | :------: | :----: |
   | `GESTIONAR_USUARIOS`       | sí            | no       | no     |
   | `GESTIONAR_CURSOS`         | sí            | no       | no     |
   | `GESTIONAR_CALIFICACIONES` | sí            | sí       | no     |
   | `VER_CALIFICACIONES`       | sí            | sí       | sí     |
   | `VER_CURSOS`               | sí            | sí       | sí     |

3. **Errores**
   - Argumentos nulos o en blanco, correos mal formados y roles nulos producen
     `IllegalArgumentException`.
   - Guardar un `correo` ya usado por otro `id` produce `IllegalStateException`. Guardar el
     mismo `id` reemplaza al usuario existente.
   - Un `id` o `correo` desconocido no es error: produce `Optional.empty()`, `false` o lista vacía.

## Fuera de alcance

Base de datos, cifrado de contraseñas, sesiones, JWT, UI y concurrencia distribuida.
El DAO es en memoria; la interfaz permite sustituirlo por una implementación JDBC después.
