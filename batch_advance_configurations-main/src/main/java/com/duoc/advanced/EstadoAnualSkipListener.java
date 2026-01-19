package com.duoc.advanced;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

import com.duoc.business.EstadoFinancieroAnual;
import com.duoc.items.ErrorEstadoItemWriter;

@Component
public class EstadoAnualSkipListener implements SkipListener<EstadoFinancieroAnual, EstadoFinancieroAnual> {

    private static final Logger logger = LoggerFactory.getLogger(EstadoAnualSkipListener.class);

    private final ErrorEstadoItemWriter errorWriter;

    public EstadoAnualSkipListener(ErrorEstadoItemWriter errorWriter) {
        this.errorWriter = errorWriter;
        logger.info("Creando EstadoAnualSkipListener.");
    }

    @Override
    public void onSkipInRead(Throwable t) {
        logger.warn("Skip en READ (EstadoFinancieroAnual) | error={}", t.getMessage());
    }

    @Override
    public void onSkipInProcess(EstadoFinancieroAnual item, Throwable t) {
        logger.warn("Skip en PROCESS (EstadoFinancieroAnual) | item={} | error={}",
                item, t.getMessage());

        if (item == null) return;

        try {
            errorWriter.writeError(item);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en errores_estados.csv", e);
        }
    }

    @Override
    public void onSkipInWrite(EstadoFinancieroAnual item, Throwable t) {
        logger.warn("Skip en WRITE (EstadoFinancieroAnual) | item={} | error={}",
                item, t.getMessage());

        if (item == null) return;

        try {
            errorWriter.writeError(item);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en errores_estados.csv", e);
        }
    }
}
