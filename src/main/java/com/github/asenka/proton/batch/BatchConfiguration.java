package com.github.asenka.proton.batch;

import com.github.asenka.proton.jpa.entity.User;
import com.github.asenka.proton.jpa.repository.UserRepository;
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
public class BatchConfiguration {

    public static final int CHUNK_SIZE = 500;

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
                .processor(CSVUser::fromUser)
                .writer(itemWriter)
                .build();
    }

    @Bean
    public RepositoryItemReader<User> itemReader(UserRepository userRepository) {
        return new RepositoryItemReaderBuilder<User>()
                .name("userRepositoryReader")
                .repository(userRepository)
                .methodName("findAll")
                .sorts(Map.of("id", Sort.Direction.ASC))
                .pageSize(CHUNK_SIZE)
                .build();
    }

    @Bean
    public FlatFileItemWriter<CSVUser> itemWriter(
            @Value("${batch.output.users-file:output/users.csv}") String outputFile
    ) throws IOException {

        Path outputPath = Path.of(outputFile).toAbsolutePath().normalize();
        Path parentDirectory = outputPath.getParent();

        if (parentDirectory != null) {
            Files.createDirectories(parentDirectory);
        }

        log.info("User CSV export will be written to {}", outputPath);

        return new FlatFileItemWriterBuilder<CSVUser>()
                .name("userCsvWriter")
                .resource(new FileSystemResource(outputPath))
                .delimited()
                .delimiter(";")
                .names("id", "username", "email", "articlesCount", "commentsCount")
                .headerCallback(writer -> writer.write("id;username;email;articlesCount;commentsCount"))
                .shouldDeleteIfExists(true)
                .build();
    }
}
