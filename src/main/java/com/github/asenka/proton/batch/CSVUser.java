package com.github.asenka.proton.batch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CSVUser {

    private Long id;
    private String username;
    private String email;
    private Long articlesCount;
    private Long commentsCount;
}
