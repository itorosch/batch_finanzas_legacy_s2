package com.duoc.items;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.duoc.business.MovimientoDiario;

@Component
public class ErrorMovimientoItemWriter {

    private static final Logger logger = LoggerFactory.getLogger(ErrorMovimientoItemWriter.class);

    private static final String FILE_NAME = "errores_movimientos.csv";

    private final Object lock = new Object();
    private BufferedWriter writer;

    private void ensureOpen() throws IOException {
        if (writer == null) {
            writer = new BufferedWriter(new FileWriter(FILE_NAME, true));
        }
    }

    public void close() throws IOException {
        synchronized (lock) {
            if (writer != null) {
                writer.close();
                writer = null;
            }
        }
    }

    public void writeError(MovimientoDiario item) throws IOException {
        if (item == null) return;

        synchronized (lock) {
            ensureOpen();

            writer.write(String.format(
                    "%s,%s,%s,%s",
                    item.getId(),
                    item.getFecha(),
                    item.getMonto(),
                    item.getTipo()
            ));
            writer.newLine();
            writer.flush();
        }

        logger.info("Error registrado en {}: {}", FILE_NAME, item);
    }
}
