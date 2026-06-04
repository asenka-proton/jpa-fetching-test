package com.github.asenka.proton.batch;

import com.github.asenka.proton.jpa.entity.User;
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

    public static CSVUser fromUser(User user) {
        return CSVUser.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .articlesCount(user.getArticles() != null ? (long) user.getArticles().size() : null)
                .commentsCount(user.getComments() != null ? (long) user.getComments().size() : null)
                .build();
    }
}
