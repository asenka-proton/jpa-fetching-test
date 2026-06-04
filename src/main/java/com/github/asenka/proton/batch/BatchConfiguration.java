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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Map;

@Slf4j
@Configuration
public class BatchConfiguration {

    public static final int CHUNK_SIZE = 1000;

    @Bean
    public Job exportUsersJob(JobRepository jobRepository, Step exportUsersStep) {
        return new JobBuilder("exportUsersJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(exportUsersStep)
                .build();
    }

    @Bean
    public Step exportUsersStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            RepositoryItemReader<User> itemReader,
            ItemWriter<User> itemWriter
    ) {
        return new StepBuilder("exportUsersStep", jobRepository)
                .<User, User>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(itemReader)
                .writer(itemWriter)
                .build();
    }

    @Bean
    public RepositoryItemReader<User> userReader(UserRepository userRepository) {
        return new RepositoryItemReaderBuilder<User>()
                .name("userRepositoryReader")
                .repository(userRepository)
                .methodName("findAll")
                .sorts(Map.of("id", Sort.Direction.ASC))
                .pageSize(CHUNK_SIZE)
                .build();
    }

    @Bean
    public ItemWriter<User> fakeItemWriter() {

        return chunk -> {
            log.info("Writing chunk of {} users", chunk.size());

            if (log.isTraceEnabled()) {
                chunk.forEach(user -> log.trace("User: {}", user));
            }
        };
    }
}
