package com.duoc.items;

import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemStream;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.batch.item.ExecutionContext;

import com.duoc.business.MovimientoDiario;

@Component
public class VentasItemReader implements ItemReader<MovimientoDiario>, ItemStream {

    private final FlatFileItemReader<MovimientoDiario> delegate;

    public VentasItemReader() {
        this.delegate = new FlatFileItemReaderBuilder<MovimientoDiario>()
                .name("movimientosItemReader")
                .resource(new ClassPathResource("data/movimientos_financieros_diarios.csv"))
                .linesToSkip(1)
                .delimited()
                .names("id", "fecha", "monto", "tipo")
                .targetType(MovimientoDiario.class)
                .build();

        this.delegate.setStrict(false);
    }

    @Override
    public MovimientoDiario read() throws Exception {
        return delegate.read();
    }

    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        delegate.open(executionContext);
    }

    @Override
    public void close() throws ItemStreamException {
        delegate.close();
    }

    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        delegate.update(executionContext);
    }
}
