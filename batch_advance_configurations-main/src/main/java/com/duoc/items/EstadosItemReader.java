package com.duoc.items;

import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemStream;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.support.SynchronizedItemStreamReader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.duoc.business.EstadoFinancieroAnual;

@Component
public class EstadosItemReader implements ItemReader<EstadoFinancieroAnual>, ItemStream {

    private final FlatFileItemReader<EstadoFinancieroAnual> delegate;
    private final SynchronizedItemStreamReader<EstadoFinancieroAnual> synchronizedReader;

    public EstadosItemReader() {
        this.delegate = new FlatFileItemReaderBuilder<EstadoFinancieroAnual>()
                .name("estadosItemReader")
                .resource(new ClassPathResource("data/estados_financieros_anuales.csv"))
                .linesToSkip(1)
                .delimited()
                .names("cuentaId", "fecha", "transaccion", "monto", "descripcion")
                .targetType(EstadoFinancieroAnual.class)
                .build();

        // Si el archivo no existe, NO falla el job (solo lee vacío)
        this.delegate.setStrict(false);

        // Importante para steps concurrentes (multi-thread)
        this.synchronizedReader = new SynchronizedItemStreamReader<>();
        this.synchronizedReader.setDelegate(this.delegate);
    }

    @Override
    public EstadoFinancieroAnual read() throws Exception {
        return synchronizedReader.read();
    }

    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        synchronizedReader.open(executionContext);
    }

    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        synchronizedReader.update(executionContext);
    }

    @Override
    public void close() throws ItemStreamException {
        synchronizedReader.close();
    }
}
