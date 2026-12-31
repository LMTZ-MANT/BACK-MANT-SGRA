# Evidencias de la práctica 2 del SGRA

## RE-02 · Arranque del backend

- [Registro inicial de Maven](antes.txt). Extracto de la revisión `320c712` con el error de carga de Key Vault.
- [Inspección del JAR](paqueteRE02.txt). El paquete de `07cb1de` conserva PostgreSQL y excluye H2 y los recursos de prueba.
- [Evidencias de RE-02](Evidencias_RE02.zip). Incluye la comparación, los informes y las instrucciones de reproducción.

## Validación integrada · 5b9d65a

- [Clase de paginación](PaginationRegressionTest.java) y [reporte de Surefire](PaginationRegressionTest.txt) con los 24 casos del historial.
- [Extracto de Maven](Simulacion_Maven_5b9d65a.txt) y [captura de VS Code](simulacion.png) con las 33 pruebas superadas.
- [Evidencias de la ejecución conjunta](Evidencias_Validacion_Simulada.zip). Incluye los informes de las cuatro clases de prueba.

Las 33 pruebas corresponden al backend en un entorno de pruebas local. La paginación usa MockMvc y un servicio simulado. El arranque utiliza H2 y el correo se verifica mediante un servicio simulado.

## Reproducción en PowerShell

Desde la raíz de una copia de la rama de la práctica, copiar la clase auxiliar al directorio de pruebas y ejecutar Maven.

```powershell
Copy-Item docs/evidencias/PaginationRegressionTest.java src/test/java/
.\mvnw.cmd -B -ntp "-Dtest=BackendApplicationTests,StudentRequestServiceImplTest,ExcelHelperReengineeringTest,PaginationRegressionTest" test
```
