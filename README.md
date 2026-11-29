# DAO de usuarios — Control escolar (Maven, en memoria)

Proyecto Java 17 + Maven + JUnit 5, construido desde cero siguiendo el ciclo TDD de
[TDD With AI Agents](https://realpython.com/tdd-ai-agents/):

1. Contrato escrito en `CONTRATO.md` y primeros dos tests a mano.
2. El agente propuso más tests **sin ver implementación** (build en rojo).
3. Revisión y endurecimiento: se corrigió un test de correo duplicado que en realidad usaba
   correos distintos, y se completaron matriz de permisos, errores y casos límite.
4. Implementación con `src/test/**` cercado mediante permisos OpenCode V2.
5. Revisión del diff: las decisiones no pedidas se cubrieron con tests adicionales.

## Ejecutar

No necesitas instalar Maven: usa el wrapper incluido.

```bat
mvnw.cmd test
```

Si ya tienes Maven instalado, también funciona:

```bat
mvn test
```

El wrapper descarga Maven 3.9.9 y las dependencias desde Maven Central la primera vez.
El resultado esperado es **56 tests, 0 fallos**.

## Estructura

```
.
├── pom.xml                         # JUnit 5, Java 17, Surefire
├── mvnw / mvnw.cmd                 # Maven Wrapper
├── .mvn/wrapper/                   # configuración del wrapper
├── CONTRATO.md                     # promesas públicas del DAO
├── src/main/java/com/escuela/dao/
│   ├── Permiso.java                # acciones
│   ├── Rol.java                    # ADMINISTRADOR / PROFESOR / ALUMNO
│   ├── Usuario.java                # entidad inmutable (record)
│   ├── UsuarioDao.java             # interfaz
│   └── UsuarioDaoMemoria.java      # implementación en memoria
└── src/test/java/com/escuela/dao/
    └── UsuarioDaoTest.java         # 56 pruebas JUnit 5
```

## API

| Método | Promesa |
| --- | --- |
| `guardar(Usuario)` | Inserta o reemplaza por `id`; rechaza correo ajeno. |
| `buscarPorId` / `buscarPorCorreo` | `Optional`, nunca `null`; correo sin mayúsculas. |
| `listar` / `listarPorRol` | Listas inmutables ordenadas por `id`. |
| `eliminar(id)` | `true` sólo si borró algo. |
| `autenticar(correo, hash)` | Sólo activos con hash coincidente. |
| `tienePermiso(id, permiso)` | Según `CONTRATO.md`; inactivos => `false`. |

## Cercar los tests en otra iteración

Mientras un agente implemente, crea temporalmente `.opencode/opencode.jsonc`:

```jsonc
{
  "$schema": "https://opencode.ai/config.json",
  "permissions": [
    { "action": "edit", "resource": "src/test/**", "effect": "deny" }
  ]
}
```

Quítalo cuando vuelvas a pedir tests. En esta sesión se usó y se eliminó al terminar.

## Limitaciones

Persistencia sólo en memoria; sin hashing real de contraseñas, sesiones ni permisos por
registro (por ejemplo, "un alumno ve sólo sus calificaciones" sería otra vuelta del ciclo).
La interfaz permite añadir un `UsuarioDaoJdbc` sin cambiar los tests.
