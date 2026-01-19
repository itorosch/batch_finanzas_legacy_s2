package com.duoc.items;

import java.io.IOException;
import java.io.Writer;

import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import com.duoc.business.MovimientoDiario;

@Configuration
public class VentasItemWriter {

    @Bean
    public FlatFileItemWriter<MovimientoDiario> itemWriter() {
        return new FlatFileItemWriterBuilder<MovimientoDiario>()
                .name("movimientosItemWriter")
                .resource(new FileSystemResource("output.csv"))
                .headerCallback(this::writeHeader)
                .lineAggregator(item -> String.format(
                        "%s,%s,%s,%s",
                        item.getId(),
                        item.getFecha(),
                        item.getMonto(),
                        item.getTipo()
                ))
                .build();
    }

    private void writeHeader(Writer writer) throws IOException {
        writer.write("id,fecha,monto,tipo");
    }
}
