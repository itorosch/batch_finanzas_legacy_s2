package com.duoc.items;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.duoc.business.InteresTrimestral;
import com.duoc.business.MovimientoDiario;

@Component
public class ErrorItemWriter {

    private static final Logger logger = LoggerFactory.getLogger(ErrorItemWriter.class);

    private BufferedWriter writer;

    public void open() throws IOException {
        writer = new BufferedWriter(new FileWriter("errores.csv", true));
    }

    public void close() throws IOException {
        if (writer != null) {
            writer.close();
        }
    }

    public void writeError(Object item) throws IOException {
        if (writer == null) {
            throw new IllegalStateException("El archivo de errores no está abierto.");
        }

        String line;

        if (item instanceof MovimientoDiario md) {
            line = String.format(
                    "%s,%s,%s,%s",
                    md.getId(),
                    md.getFecha(),
                    md.getMonto(),
                    md.getTipo()
            );
        } else if (item instanceof InteresTrimestral it) {
            line = String.format(
                    "%s,%s,%s,%s,%s",
                    it.getCuentaId(),
                    it.getNombre(),
                    it.getSaldo(),
                    it.getEdad(),
                    it.getTipo()
            );
        } else {
            line = String.valueOf(item);
        }

        writer.write(line);
        writer.newLine();
        writer.flush();

        logger.info("Error registrado en errores.csv: {}", item);
    }
}
