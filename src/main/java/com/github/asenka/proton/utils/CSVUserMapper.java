package com.github.asenka.proton.utils;

import com.github.asenka.proton.batch.CSVUser;
import com.github.asenka.proton.jpa.entity.User;
import jakarta.annotation.Nullable;

public final class CSVUserMapper {

    @Nullable
    public static CSVUser map(@Nullable User user) {
        if (user == null) {
            return null;
        }
        return CSVUser.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .articlesCount(user.getArticles() != null ? (long) user.getArticles().size() : null)
                .commentsCount(user.getComments() != null ? (long) user.getComments().size() : null)
                .build();
    }

    private CSVUserMapper() {
    }
}
