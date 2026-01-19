package com.duoc.items;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.duoc.business.InvalidDataException;
import com.duoc.business.MovimientoDiario;

@Component
public class VentasItemProcessor implements ItemProcessor<MovimientoDiario, MovimientoDiario> {

    private static final Logger logger = LoggerFactory.getLogger(VentasItemProcessor.class);

    // yyyy-MM-dd estricto (rechaza yyyy/MM/dd)
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    @Override
    public MovimientoDiario process(MovimientoDiario item) throws Exception {

        // --- fecha válida yyyy-MM-dd ---
        String fecha = item.getFecha();
        try {
            LocalDate.parse(fecha, FMT);
        } catch (Exception e) {
            logger.warn("Fecha inválida (formato debe ser yyyy-MM-dd) | id={} | fecha={}", item.getId(), fecha);
            throw new InvalidDataException("Fecha inválida (formato debe ser yyyy-MM-dd)");
        }

        // --- monto no nulo y > 0 ---
        BigDecimal monto = item.getMonto();
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("Monto inválido (debe ser > 0) | id={} | monto={}", item.getId(), monto);
            throw new InvalidDataException("Monto inválido (debe ser > 0)");
        }

        // --- tipo válido ---
        String tipo = item.getTipo();
        if (tipo == null) {
            throw new InvalidDataException("Tipo nulo");
        }
        tipo = tipo.trim().toLowerCase();
        if (!tipo.equals("debito") && !tipo.equals("credito")) {
            logger.warn("Tipo inválido (debe ser debito o credito) | id={} | tipo={}", item.getId(), item.getTipo());
            throw new InvalidDataException("Tipo inválido (debe ser debito o credito)");
        }

        // normalizamos el tipo (por si venía con espacios)
        item.setTipo(tipo);

        return item;
    }
}
