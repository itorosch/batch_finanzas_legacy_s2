package com.duoc.items;

import java.io.IOException;
import java.io.Writer;

import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import com.duoc.business.InteresTrimestral;

@Configuration
public class InteresesItemWriter {

    @Bean
    public FlatFileItemWriter<InteresTrimestral> interesesWriter() {
        return new FlatFileItemWriterBuilder<InteresTrimestral>()
                .name("interesesItemWriter")
                .resource(new FileSystemResource("intereses_output.csv"))
                .headerCallback(this::writeHeader)
                .lineAggregator(item -> String.format(
                        "%s,%s,%s,%s,%s",
                        item.getCuentaId(),
                        item.getNombre(),
                        item.getSaldo(),
                        item.getEdad(),
                        item.getTipo()
                ))
                .build();
    }

    private void writeHeader(Writer writer) throws IOException {
        writer.write("cuentaId,nombre,saldo,edad,tipo");
    }
}
