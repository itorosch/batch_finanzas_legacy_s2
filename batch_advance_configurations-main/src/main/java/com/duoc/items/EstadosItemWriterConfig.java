package com.duoc.items;

import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import com.duoc.business.EstadoFinancieroAnual;

@Configuration
public class EstadosItemWriterConfig {

    @Bean
    public FlatFileItemWriter<EstadoFinancieroAnual> estadosItemWriter() {
        return new FlatFileItemWriterBuilder<EstadoFinancieroAnual>()
                .name("estadosItemWriter")
                .resource(new FileSystemResource("estados_output.csv"))
                .delimited()
                .delimiter(",")
                .names("cuentaId", "fecha", "transaccion", "monto", "descripcion")
                .headerCallback(writer -> writer.write("cuentaId,fecha,transaccion,monto,descripcion"))
                .append(false)
                .build();
    }
}
