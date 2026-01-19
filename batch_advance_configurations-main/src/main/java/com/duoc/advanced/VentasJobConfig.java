package com.duoc.advanced;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.repeat.policy.SimpleCompletionPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScans;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.duoc.business.EstadoFinancieroAnual;
import com.duoc.business.InteresTrimestral;
import com.duoc.business.MovimientoDiario;
import com.duoc.items.ErrorEstadoItemWriter;
import com.duoc.items.ErrorInteresItemWriter;
import com.duoc.items.ErrorMovimientoItemWriter;
import com.duoc.items.EstadosItemProcessor;
import com.duoc.items.EstadosItemReader;
import com.duoc.items.InteresesItemProcessor;
import com.duoc.items.InteresesItemReader;
import com.duoc.items.VentasItemProcessor;
import com.duoc.items.VentasItemReader;
import com.duoc.jobs.CustomDecider;

@Configuration
@EnableBatchProcessing
@Import(DataSourceConfiguration.class)
@ComponentScans({
        @ComponentScan(basePackages = "com.duoc.items"),
        @ComponentScan(basePackages = "com.duoc.jobs"),
        @ComponentScan(basePackages = "com.duoc.advanced")
})
public class VentasJobConfig {

    // =========================
    // JOB (3 pasos en secuencia)
    // =========================
    @Bean
    public Job ventasJob(
            JobRepository jobRepository,
            Step consolidacionDiariaStep,
            Step interesesTrimestralesStep,
            Step estadosAnualesStep,
            CustomDecider decider,
            JobCompletionListener listener
    ) {
        return new JobBuilder("ventasJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(listener)
                .start(consolidacionDiariaStep)
                .next(interesesTrimestralesStep)
                .next(estadosAnualesStep)
                .next(decider)
                .on("COMPLETED").end()
                .from(decider).on("RETRY").to(consolidacionDiariaStep)
                .end()
                .build();
    }

    // =========================
    // STEP 1: movimientos diarios
    // =========================
    @Bean
    public Step consolidacionDiariaStep(
            JobRepository jobRepository,
            JdbcTransactionManager transactionManager,
            VentasItemReader itemReader,
            VentasItemProcessor itemProcessor,
            FlatFileItemWriter<MovimientoDiario> itemWriter,
            ErrorMovimientoItemWriter errorMovimientoItemWriter,
            FileVerificationSkipper fileVerificationSkipper,
            SkipListener<MovimientoDiario, MovimientoDiario> skipListener,
            StepExecutionListener errorFileStepExecutionListener,
            ThreadPoolTaskExecutor taskExecutor
    ) {
        return new StepBuilder("consolidacionDiariaStep", jobRepository)
                .<MovimientoDiario, MovimientoDiario>chunk(new SimpleCompletionPolicy(2), transactionManager)
                .reader(itemReader)
                .processor(itemProcessor)
                .writer(itemWriter)
                .faultTolerant()
                .skipPolicy(fileVerificationSkipper)
                .listener(skipListener)
                .listener(errorFileStepExecutionListener)
                .taskExecutor(taskExecutor)
                .build();
    }

    // =========================
    // STEP 2: intereses trimestrales
    // =========================
    @Bean
    public Step interesesTrimestralesStep(
            JobRepository jobRepository,
            JdbcTransactionManager transactionManager,
            InteresesItemReader itemReader,
            InteresesItemProcessor itemProcessor,
            FlatFileItemWriter<InteresTrimestral> itemWriter,
            ErrorInteresItemWriter errorInteresItemWriter,
            FileVerificationSkipper fileVerificationSkipper,
            SkipListener<InteresTrimestral, InteresTrimestral> skipListener,
            StepExecutionListener errorFileStepExecutionListener,
            ThreadPoolTaskExecutor taskExecutor
    ) {
        return new StepBuilder("interesesTrimestralesStep", jobRepository)
                .<InteresTrimestral, InteresTrimestral>chunk(new SimpleCompletionPolicy(2), transactionManager)
                .reader(itemReader)
                .processor(itemProcessor)
                .writer(itemWriter)
                .faultTolerant()
                .skipPolicy(fileVerificationSkipper)
                .listener(skipListener)
                .listener(errorFileStepExecutionListener)
                .taskExecutor(taskExecutor)
                .build();
    }

    // =========================
    // STEP 3: estados anuales
    // =========================
    @Bean
    public Step estadosAnualesStep(
            JobRepository jobRepository,
            JdbcTransactionManager transactionManager,
            EstadosItemReader itemReader,
            EstadosItemProcessor itemProcessor,
            FlatFileItemWriter<EstadoFinancieroAnual> itemWriter,
            ErrorEstadoItemWriter errorEstadoItemWriter,
            FileVerificationSkipper fileVerificationSkipper,
            SkipListener<EstadoFinancieroAnual, EstadoFinancieroAnual> skipListener,
            StepExecutionListener errorFileStepExecutionListener,
            ThreadPoolTaskExecutor taskExecutor
    ) {
        return new StepBuilder("estadosAnualesStep", jobRepository)
                .<EstadoFinancieroAnual, EstadoFinancieroAnual>chunk(new SimpleCompletionPolicy(2), transactionManager)
                .reader(itemReader)
                .processor(itemProcessor)
                .writer(itemWriter)
                .faultTolerant()
                .skipPolicy(fileVerificationSkipper)
                .listener(skipListener)
                .listener(errorFileStepExecutionListener)
                .taskExecutor(taskExecutor)
                .build();
    }

    // =========================
    // Executor (igual al batch2)
    // =========================
    @Bean
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("Batch-Thread-");
        executor.initialize();
        return executor;
    }
}
