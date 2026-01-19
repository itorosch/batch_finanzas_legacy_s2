package com.duoc.items;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.duoc.business.InteresTrimestral;
import com.duoc.business.InvalidDataException;

@Component
public class InteresesItemProcessor implements ItemProcessor<InteresTrimestral, InteresTrimestral> {

    private static final Logger logger = LoggerFactory.getLogger(InteresesItemProcessor.class);

    @Override
    public InteresTrimestral process(InteresTrimestral item) throws Exception {

        // --- cuentaId obligatorio ---
        Integer cuentaId = item.getCuentaId();
        if (cuentaId == null) {
            throw new InvalidDataException("cuentaId nulo");
        }

        // --- saldo obligatorio y > 0 ---
        BigDecimal saldo = item.getSaldo();
        if (saldo == null || saldo.compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn(
                "Saldo inválido (debe ser > 0) | cuentaId={} | saldo={}",
                cuentaId, saldo
            );
            throw new InvalidDataException("Saldo inválido (debe ser > 0)");
        }

        // --- edad válida 0..99 ---
        Integer edad = item.getEdad();
        if (edad == null || edad < 0 || edad > 99) {
            logger.warn(
                "Edad inválida (debe ser 0..99) | cuentaId={} | edad={}",
                cuentaId, edad
            );
            throw new InvalidDataException("Edad inválida (debe ser 0..99)");
        }

        // --- tipo válido ---
        String tipo = item.getTipo();
        if (tipo == null) {
            throw new InvalidDataException("Tipo nulo");
        }

        tipo = tipo.trim().toLowerCase();
        if (!tipo.equals("ahorro")
                && !tipo.equals("prestamo")
                && !tipo.equals("hipoteca")) {

            logger.warn(
                "Tipo inválido | cuentaId={} | tipo={}",
                cuentaId, item.getTipo()
            );
            throw new InvalidDataException(
                "Tipo inválido (ahorro/prestamo/hipoteca)"
            );
        }

        item.setTipo(tipo);
        return item;
    }
}
