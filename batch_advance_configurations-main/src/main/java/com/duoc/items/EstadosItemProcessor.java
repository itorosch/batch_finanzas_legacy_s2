package com.duoc.items;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import com.duoc.business.EstadoFinancieroAnual;
import com.duoc.business.InvalidDataException;

@Component
public class EstadosItemProcessor implements ItemProcessor<EstadoFinancieroAnual, EstadoFinancieroAnual> {

    private static final Logger logger = LoggerFactory.getLogger(EstadosItemProcessor.class);

    private static final Pattern FECHA_OK = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    @Override
    public EstadoFinancieroAnual process(EstadoFinancieroAnual item) throws Exception {

        Integer cuentaId = item.getCuentaId();
        if (cuentaId == null) {
            throw new InvalidDataException("cuentaId nulo");
        }

        // --- fecha obligatoria y formato yyyy-MM-dd ---
        String fecha = item.getFecha();
        if (fecha == null || fecha.trim().isEmpty()) {
            logger.warn("Fecha nula/vacía | cuentaId={}", cuentaId);
            throw new InvalidDataException("Fecha nula/vacía");
        }
        fecha = fecha.trim();
        if (!FECHA_OK.matcher(fecha).matches()) {
            logger.warn("Fecha inválida (formato debe ser yyyy-MM-dd) | cuentaId={} | fecha={}", cuentaId, fecha);
            throw new InvalidDataException("Fecha inválida (formato debe ser yyyy-MM-dd)");
        }
        item.setFecha(fecha);

        // --- transaccion válida ---
        String transaccion = item.getTransaccion();
        if (transaccion == null) {
            throw new InvalidDataException("Transacción nula");
        }
        transaccion = transaccion.trim().toLowerCase();
        if (!transaccion.equals("deposito") && !transaccion.equals("retiro") && !transaccion.equals("compra")) {
            logger.warn("Transacción inválida | cuentaId={} | transaccion={}", cuentaId, item.getTransaccion());
            throw new InvalidDataException("Transacción inválida (deposito/retiro/compra)");
        }
        item.setTransaccion(transaccion);

        // --- monto obligatorio y > 0 ---
        BigDecimal monto = item.getMonto();
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("Monto inválido (debe ser > 0) | cuentaId={} | monto={}", cuentaId, monto);
            throw new InvalidDataException("Monto inválido (debe ser > 0)");
        }

        // --- descripcion obligatoria ---
        String descripcion = item.getDescripcion();
        if (descripcion == null || descripcion.trim().isEmpty()) {
            logger.warn("Descripción vacía | cuentaId={} | fecha={}", cuentaId, fecha);
            throw new InvalidDataException("Descripción vacía");
        }
        item.setDescripcion(descripcion.trim());

        return item;
    }
}
