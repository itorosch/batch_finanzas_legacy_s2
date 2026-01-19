package com.duoc.advanced;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

import com.duoc.business.InteresTrimestral;
import com.duoc.items.ErrorInteresItemWriter;

@Component
public class InteresSkipListener implements SkipListener<InteresTrimestral, InteresTrimestral> {

    private static final Logger logger = LoggerFactory.getLogger(InteresSkipListener.class);

    private final ErrorInteresItemWriter errorWriter;

    public InteresSkipListener(ErrorInteresItemWriter errorWriter) {
        this.errorWriter = errorWriter;
        logger.info("Creando InteresSkipListener.");
    }

    @Override
    public void onSkipInRead(Throwable t) {
        // No tenemos item todavía en read, no escribimos nada
        logger.warn("Skip en READ (InteresTrimestral) | error={}", t.getMessage());
    }

    @Override
    public void onSkipInProcess(InteresTrimestral item, Throwable t) {
        // Aquí sí tenemos el item que falló
        logger.warn("Skip en PROCESS (InteresTrimestral) | cuentaId={} | error={}",
                item != null ? item.getCuentaId() : null,
                t.getMessage());

        if (item == null) return;

        try {
            errorWriter.writeError(item);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en errores_intereses.csv", e);
        }
    }

    @Override
    public void onSkipInWrite(InteresTrimestral item, Throwable t) {
        logger.warn("Skip en WRITE (InteresTrimestral) | cuentaId={} | error={}",
                item != null ? item.getCuentaId() : null,
                t.getMessage());

        if (item == null) return;

        try {
            errorWriter.writeError(item);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en errores_intereses.csv", e);
        }
    }
}
