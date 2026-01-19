package com.duoc.advanced;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.stereotype.Component;

import com.duoc.items.ErrorEstadoItemWriter;
import com.duoc.items.ErrorInteresItemWriter;
import com.duoc.items.ErrorMovimientoItemWriter;

@Component
public class ErrorFileStepExecutionListener implements StepExecutionListener {

    private static final Logger logger = LoggerFactory.getLogger(ErrorFileStepExecutionListener.class);

    private final ErrorMovimientoItemWriter errorMovimientoItemWriter;
    private final ErrorInteresItemWriter errorInteresItemWriter;
    private final ErrorEstadoItemWriter errorEstadoItemWriter;

    public ErrorFileStepExecutionListener(
            ErrorMovimientoItemWriter errorMovimientoItemWriter,
            ErrorInteresItemWriter errorInteresItemWriter,
            ErrorEstadoItemWriter errorEstadoItemWriter
    ) {
        this.errorMovimientoItemWriter = errorMovimientoItemWriter;
        this.errorInteresItemWriter = errorInteresItemWriter;
        this.errorEstadoItemWriter = errorEstadoItemWriter;
        logger.info("Se ejecuto el ErrorFileStepExecutionListener");
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        String stepName = stepExecution.getStepName();
        logger.info("Inicio step | step={}", stepName);

        // OJO: no abrimos archivos aquí.
        // Los writers se abren solos al escribir (lazy open).
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        String stepName = stepExecution.getStepName();
        logger.info("Fin step | step={}", stepName);

        try {
            if ("consolidacionDiariaStep".equals(stepName)) {
                errorMovimientoItemWriter.close();
            } else if ("interesesTrimestralesStep".equals(stepName)) {
                errorInteresItemWriter.close();
            } else if ("estadosAnualesStep".equals(stepName)) {
                errorEstadoItemWriter.close();
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cerrar archivo de errores para step=" + stepName, e);
        }

        return stepExecution.getExitStatus();
    }
}
