package com.github.asenka.proton.batch;

import com.github.asenka.proton.batch.annotation.CSV;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CSVUser {

    @CSV
    private Long id;
    @CSV
    private String username;
    @CSV
    private String email;
    @CSV
    private Long articlesCount;
    @CSV
    private Long commentsCount;
}
