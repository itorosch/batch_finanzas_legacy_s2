package com.duoc.items;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.duoc.business.EstadoFinancieroAnual;

@Component
public class ErrorEstadoItemWriter {

    private static final Logger logger = LoggerFactory.getLogger(ErrorEstadoItemWriter.class);

    private static final String FILE_NAME = "errores_estados.csv";

    private final Object lock = new Object();
    private BufferedWriter writer;

    /**
     * Abre el archivo SOLO si aún no está abierto (lazy open).
     */
    private void ensureOpen() throws IOException {
        if (writer == null) {
            writer = new BufferedWriter(new FileWriter(FILE_NAME, true)); // append=true
        }
    }

    /**
     * Cierra el archivo si está abierto (seguro aunque nunca se haya abierto).
     */
    public void close() throws IOException {
        synchronized (lock) {
            if (writer != null) {
                writer.close();
                writer = null;
            }
        }
    }

    /**
     * Escribe un registro inválido al archivo de errores.
     * Se abre automáticamente si no estaba abierto.
     */
    public void writeError(EstadoFinancieroAnual item) throws IOException {
        if (item == null) return;

        synchronized (lock) {
            ensureOpen();

            writer.write(String.format(
                    "%s,%s,%s,%s,%s",
                    item.getCuentaId(),
                    item.getFecha(),
                    item.getTransaccion(),
                    item.getMonto(),
                    item.getDescripcion()
            ));
            writer.newLine();
            writer.flush();
        }

        logger.info("Error registrado en {}: {}", FILE_NAME, item);
    }
}
