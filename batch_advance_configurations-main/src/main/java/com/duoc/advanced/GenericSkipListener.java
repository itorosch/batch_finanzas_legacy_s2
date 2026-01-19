package com.duoc.advanced;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

import com.duoc.business.InteresTrimestral;
import com.duoc.business.MovimientoDiario;
import com.duoc.items.ErrorInteresItemWriter;
import com.duoc.items.ErrorMovimientoItemWriter;

@Component
public class GenericSkipListener implements SkipListener<Object, Object> {

    private static final Logger logger = LoggerFactory.getLogger(GenericSkipListener.class);

    private final ErrorMovimientoItemWriter errorMovimientoItemWriter;
    private final ErrorInteresItemWriter errorInteresItemWriter;

    public GenericSkipListener(ErrorMovimientoItemWriter errorMovimientoItemWriter,
                               ErrorInteresItemWriter errorInteresItemWriter) {
        this.errorMovimientoItemWriter = errorMovimientoItemWriter;
        this.errorInteresItemWriter = errorInteresItemWriter;
        logger.info("Creando GenericSkipListener.");
    }

    @Override
    public void onSkipInRead(Throwable t) {
        // En errores de lectura (parsing), normalmente no tenemos el objeto ya mapeado.
        logger.warn("Skip en lectura: {}", t.getMessage());
    }

    @Override
    public void onSkipInWrite(Object item, Throwable t) {
        logger.warn("Skip en escritura: {} | error={}", item, t.getMessage());
        // Si lo necesitas después, también lo escribimos, pero por ahora lo dejamos solo en log.
    }

    @Override
    public void onSkipInProcess(Object item, Throwable t) {
        logger.warn("Skip en proceso: {} | error={}", item, t.getMessage());

        try {
            if (item instanceof MovimientoDiario md) {
                errorMovimientoItemWriter.writeError(md);
                return;
            }

            if (item instanceof InteresTrimestral it) {
                errorInteresItemWriter.writeError(it);
                return;
            }

            logger.warn("Tipo no soportado para archivo de errores: {}", item);

        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en el archivo de errores", e);
        }
    }
}
