````md
# Proyecto Spring Batch – batch_finanzas_legacy_s2

## Descripción general

El proyecto **batch_finanzas_legacy_s2** es una evolución directa del proyecto anterior **batch2**, orientado al procesamiento batch de información financiera proveniente de sistemas legacy.

La solución utiliza **Spring Batch** para procesar múltiples archivos CSV, validarlos, separar registros válidos e inválidos y generar archivos de salida y archivos de error de forma controlada y tolerante a fallos.

El sistema ejecuta un **Job principal** compuesto por **tres Steps**, cada uno enfocado en un dominio financiero distinto:
- Movimientos diarios
- Cálculo de intereses trimestrales
- Estados financieros anuales

El procesamiento se realiza en paralelo y utiliza **SkipPolicy**, **SkipListener** y writers de error específicos por dominio, asegurando que los datos inválidos no detengan la ejecución del Job.

---

## Comparación con el proyecto anterior (batch2)

| Aspecto | batch2 | batch_finanzas_legacy_s2 |
|------|------|------|
| Dominio | Ventas genéricas | Finanzas legacy |
| Cantidad de Steps | 1 Step | 3 Steps |
| Archivos de entrada | 1 CSV | 3 CSV distintos |
| Manejo de errores | Básico | Avanzado por dominio |
| Writers de error | Genérico | Writers separados |
| SkipListener | Único | Uno por Step |
| Paralelismo | Parcial | Completo |
| Resultado | Consolidado simple | Outputs + errores por proceso |

---

## Steps del Job

### 1. Consolidación de Movimientos Diarios
- **Entrada:** movimientos diarios (CSV)
- **Salida:** `movimientos_output.csv`
- **Errores:** `errores_movimientos.csv`
- **Validaciones:** monto, fecha y tipo de movimiento

### 2. Cálculo de Intereses Trimestrales
- **Entrada:** cuentas financieras (CSV)
- **Salida:** `intereses_output.csv`
- **Errores:** `errores_intereses.csv`
- **Validaciones:** saldo, edad y tipo de cuenta

### 3. Estados Financieros Anuales
- **Entrada:** estados financieros anuales (CSV)
- **Salida:** `estados_output.csv`
- **Errores:** `errores_estados.csv`
- **Validaciones:** tipo de transacción y monto válido

---

## Archivos nuevos creados en batch_finanzas_legacy_s2

### Readers
- **EstadosItemReader.java**  
  Lee el archivo `estados_financieros_anuales.csv` desde el classpath.

### Processors
- **VentasItemProcessor.java**  
  Valida los movimientos diarios.
- **InteresesItemProcessor.java**  
  Valida y procesa intereses trimestrales.
- **EstadosItemProcessor.java**  
  Valida los estados financieros anuales.

### Writers de error
- **ErrorMovimientoItemWriter.java**  
  Registra errores de movimientos diarios.
- **ErrorInteresItemWriter.java**  
  Registra errores de intereses.
- **ErrorEstadoItemWriter.java**  
  Registra errores de estados financieros.

### Skip Listeners
- **VentaSkipListener.java**
- **InteresSkipListener.java**
- **EstadoAnualSkipListener.java**

Cada SkipListener maneja los registros omitidos de su Step y delega la escritura del error a su writer correspondiente.

### Configuración del Job
- **VentasJobConfig.java**  
  Define el Job `ventasJob` y sus tres Steps.
- **JobRunnerMain.java**  
  Punto de entrada para ejecutar el Job manualmente.

---

## Archivos generados al ejecutar el Job

| Tipo | Archivo |
|---|---|
| Output movimientos | `movimientos_output.csv` |
| Errores movimientos | `errores_movimientos.csv` |
| Output intereses | `intereses_output.csv` |
| Errores intereses | `errores_intereses.csv` |
| Output estados | `estados_output.csv` |
| Errores estados | `errores_estados.csv` |

---

## Requisitos previos

- **Java 21**
- **Maven 3.8+**
- **Git**

---

## Ejecución del proyecto

Desde la raíz del proyecto:

```bash
mvn clean install
````

Ejecutar el Job:

```bash
mvn spring-boot:run
```

O alternativamente:

```bash
java -jar target/batch_finanzas_legacy_s2-0.0.1-SNAPSHOT.jar
```

---

## Evidencia de ejecución

La ejecución del Job genera:

* Logs en consola mostrando la ejecución de cada Step
* Archivos de salida y archivos de error creados automáticamente
* Finalización del Job con estado **COMPLETED**

---

## Repositorio

[https://github.com/itorosch/batch_finanzas_legacy_s2](https://github.com/itorosch/batch_finanzas_legacy_s2)

---

## Conclusión

El proyecto **batch_finanzas_legacy_s2** implementa una solución batch robusta y escalable usando Spring Batch, incorporando paralelismo, manejo avanzado de errores y separación clara de responsabilidades, representando una mejora significativa respecto al proyecto **batch2**.

```
```
