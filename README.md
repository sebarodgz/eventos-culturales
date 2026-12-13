# Sistema de Gestión de Eventos Culturales Municipales

## Requisitos

- JDK 21, con `JAVA_HOME` apuntando al JDK y `java` disponible en `PATH`.
- Apache Maven 3.9.x, disponible como `mvn`. Comprueba con `mvn -version` que usa el JDK 21.
- PostgreSQL local en ejecución. El puerto previsto es `5432`. Cada integrante utiliza su propia base y sus propias credenciales.

## Base de datos local

1. Abre **Servicios** en Windows y comprueba que el servicio de PostgreSQL esté iniciado. Si `pg_isready` está disponible, ejecuta `pg_isready -h localhost -p 5432` para comprobar si el servidor acepta conexiones.
2. En pgAdmin, comprueba si ya existe `eventos_culturales`. Si falta, abre **Databases → Create → Database**, escribe `eventos_culturales` y elige como propietario el rol que usará la aplicación.
3. Como alternativa a pgAdmin, puedes crearla desde PowerShell con el cliente de PostgreSQL y un rol con permiso para crear bases. Si `createdb` no está en `PATH`, usa la ruta a `createdb.exe` del directorio `bin` de PostgreSQL. Introduce la contraseña únicamente cuando el cliente la solicite.

```powershell
createdb -h localhost -p 5432 -U mi_rol_local -W eventos_culturales
```

El rol de la aplicación debe poder conectarse a la base y crear objetos en el esquema de trabajo para que Hibernate genere las tablas.

## Variables de entorno en Windows

Abre **Editar las variables de entorno de esta cuenta** desde el menú Inicio. En **Variables de usuario**, crea o actualiza las siguientes entradas.

| Variable | Valor |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/eventos_culturales` |
| `DB_USER` | Tu rol local en PostgreSQL |
| `DB_PASSWORD` | La contraseña de ese rol |

Cierra y vuelve a abrir la terminal y el IDE para que reciban los cambios. `JPAUtil` lee las variables al inicializarse. Mantén la contraseña en la configuración local de tu cuenta de Windows.

## Compilar y ejecutar

Desde la raíz del repositorio, ejecuta lo siguiente.

```powershell
mvn -B -ntp compile
mvn javafx:run
```

Cuando Maven ya tenga las dependencias en caché, puedes compilar sin conexión con `mvn -o -B -ntp compile`. El punto de entrada actual abre la ventana JavaFX. La conexión y la actualización del esquema ocurren al llamar por primera vez a `JPAUtil.getEntityManager()`, por ejemplo desde una prueba Java temporal ejecutada con el classpath del proyecto. Cierra el `EntityManager` al terminar la prueba y llama a `JPAUtil.cerrar()` al finalizar el proceso.

Hibernate usa `hibernate.hbm2ddl.auto=update` para crear las tablas faltantes o actualizar el esquema de la base local al inicializar la unidad `eventosPU`. La base `eventos_culturales` debe existir previamente.
