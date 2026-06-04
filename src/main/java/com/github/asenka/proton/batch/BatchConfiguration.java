package com.github.asenka.proton.batch;

import com.github.asenka.proton.jpa.entity.User;
import com.github.asenka.proton.jpa.repository.UserRepository;
import com.github.asenka.proton.utils.CSVUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.data.RepositoryItemReader;
import org.springframework.batch.infrastructure.item.data.builder.RepositoryItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineAggregator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Slf4j
@Configuration
class BatchConfiguration {

    private static final int CHUNK_SIZE = 500;
    private static final String CSV_DELIMITER = ";";
    private static final Map<String, Sort.Direction> BY_ID_ASC = Map.of("id", Sort.Direction.ASC);


    @Bean
    public Job exportUserJob(JobRepository jobRepository, Step exportUserStep) {
        return new JobBuilder("exportUserJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(exportUserStep)
                .build();
    }

    @Bean
    public Step exportUserStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            RepositoryItemReader<User> itemReader,
            ItemWriter<CSVUser> itemWriter
    ) {
        return new StepBuilder("exportUserStep", jobRepository)
                .<User, CSVUser>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(itemReader)
                .processor(CSVUserMapper::map)
                .writer(itemWriter)
                .build();
    }

    @Bean
    public RepositoryItemReader<User> itemReader(UserRepository userRepository) {
        return new RepositoryItemReaderBuilder<User>()
                .name("userRepositoryReader")
                .repository(userRepository)
                .methodName("findAll")
                .sorts(BY_ID_ASC)
                .pageSize(CHUNK_SIZE)
                .build();
    }

    @Bean
    public FlatFileItemWriter<CSVUser> userCsvWriter(
            @Value("${app.batch.output.file.users}")
            String outputFile,
            DelimitedLineAggregator<CSVUser> usersLineAggregator
    ) throws IOException {

        final Path outputPath = Path.of(outputFile).toAbsolutePath().normalize();
        final Path parentDirectory = outputPath.getParent();

        if (parentDirectory != null) {
            Files.createDirectories(parentDirectory);
        }

        log.info("User CSV export will be written to {}", outputPath);

        return new FlatFileItemWriterBuilder<CSVUser>()
                .name("userCsvWriter")
                .resource(new FileSystemResource(outputPath))
                .lineAggregator(usersLineAggregator)
                .shouldDeleteIfExists(true)
                .build();
    }

    @Bean
    public DelimitedLineAggregator<CSVUser> usersLineAggregator() {
        final BeanWrapperFieldExtractor<CSVUser> fieldExtractor = new BeanWrapperFieldExtractor<>();
        fieldExtractor.setNames(new String[]{"id", "username", "email", "articlesCount", "commentsCount"});

        final DelimitedLineAggregator<CSVUser> usersLineAggregator = new DelimitedLineAggregator<>();
        usersLineAggregator.setDelimiter(CSV_DELIMITER);
        usersLineAggregator.setFieldExtractor(fieldExtractor);

        return usersLineAggregator;
    }
}
