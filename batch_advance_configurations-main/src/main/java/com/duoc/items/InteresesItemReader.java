package com.duoc.items;

import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemStream;
import org.springframework.batch.item.ItemStreamException;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.duoc.business.InteresTrimestral;

@Component
public class InteresesItemReader implements ItemReader<InteresTrimestral>, ItemStream {

    private final FlatFileItemReader<InteresTrimestral> delegate;

    public InteresesItemReader() {
        this.delegate = new FlatFileItemReaderBuilder<InteresTrimestral>()
                .name("interesesItemReader")
                .resource(new ClassPathResource("data/intereses_trimestrales.csv"))
                .linesToSkip(1)
                .delimited()
                .names("cuentaId", "nombre", "saldo", "edad", "tipo")
                .targetType(InteresTrimestral.class)
                .build();

        this.delegate.setStrict(false);
    }

    @Override
    public InteresTrimestral read() throws Exception {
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
