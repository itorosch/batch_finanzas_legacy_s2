package com.duoc.advanced;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

import com.duoc.business.MovimientoDiario;
import com.duoc.items.ErrorMovimientoItemWriter;

@Component
public class VentaSkipListener implements SkipListener<MovimientoDiario, MovimientoDiario> {

    private static final Logger logger = LoggerFactory.getLogger(VentaSkipListener.class);

    private final ErrorMovimientoItemWriter errorWriter;

    public VentaSkipListener(ErrorMovimientoItemWriter errorWriter) {
        this.errorWriter = errorWriter;
        logger.info("Creando VentaSkipListener.");
    }

    @Override
    public void onSkipInRead(Throwable t) {
        logger.warn("Skip en READ (MovimientoDiario) | error={}", t.getMessage());
    }

    @Override
    public void onSkipInProcess(MovimientoDiario item, Throwable t) {
        logger.warn("Skip en PROCESS (MovimientoDiario) | item={} | error={}", item, t.getMessage());

        if (item == null) return;

        try {
            errorWriter.writeError(item);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en errores_movimientos.csv", e);
        }
    }

    @Override
    public void onSkipInWrite(MovimientoDiario item, Throwable t) {
        logger.warn("Skip en WRITE (MovimientoDiario) | item={} | error={}", item, t.getMessage());

        if (item == null) return;

        try {
            errorWriter.writeError(item);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en errores_movimientos.csv", e);
        }
    }
}
