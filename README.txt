========================================================================
PROYECTO FINAL: FIDECOMPRO (PROGRAMACIÓN CLIENTE-SERVIDOR CONCURRENTE)
Universidad Fidélitas | III Cuatrimestre 2026 | Estudiante: Dereck Villalobos
========================================================================

INSTRUCCIONES DE INSTALACIÓN Y EJECUCIÓN EN NETBEANS IDE:

1. BASE DE DATOS MYSQL:
   - Abra MySQL Workbench o phpMyAdmin.
   - Ejecute el script ubicado en: sql/fidecompro_db.sql
   - Esto creará la base de datos 'fidecompro', sus 6 tablas y datos iniciales.
   - Si su usuario 'root' de MySQL tiene contraseña, edite la constante CONTRASENA
     en src/servidor/ConexionBD.java.

2. DRIVER JDBC EN NETBEANS:
   - Descomprima el archivo FideComproFinal.zip.
   - En NetBeans: File -> Open Project -> seleccione la carpeta FideComproFinal.
   - Clic derecho sobre 'Libraries' -> 'Add JAR/Folder...'.
   - Seleccione el conector JDBC de MySQL (mysql-connector-j-8.x.x.jar).

3. EJECUCIÓN CLIENTE-SERVIDOR CONCURRENTE:
   - Paso 1: Clic derecho en src/servidor/ServidorFideCompro.java -> Run File.
             Verá en consola el servidor escuchando en el puerto TCP 5000.
   - Paso 2: Clic derecho en src/cliente/SistemaFideCompro.java -> Run File.
             (Puede ejecutar varias instancias del cliente simultáneamente para
             demostrar la atención concurrente por hilos).

4. CREDENCIALES DE PRUEBA:
   - Usuario Administrador: admin   | Contraseña: 1234
   - Usuario Vendedor:      vendedor| Contraseña: 1234
   - Usuario Inactivo:      inactivo| Contraseña: 1234 (prueba rechazo de acceso)
