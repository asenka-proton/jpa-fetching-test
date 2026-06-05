package com.github.asenka.proton.utils;

import com.github.asenka.proton.batch.annotation.CSV;
import org.springframework.batch.infrastructure.item.file.FlatFileHeaderCallback;
import org.springframework.batch.infrastructure.item.file.transform.BeanWrapperFieldExtractor;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class CSVUtils {

    public static final String DELIMITER = ";";

    public static <T> BeanWrapperFieldExtractor<T> createFieldExtractor(Class<T> type) {
        final BeanWrapperFieldExtractor<T> fieldExtractor = new BeanWrapperFieldExtractor<>();
        fieldExtractor.setNames(CSVUtils.getFieldsToExtract(type));
        return fieldExtractor;
    }

    public static String[] getFieldsToExtract(Class<?> type) {

        final Set<Field> csvFields = getAnnotatedFields(type, CSV.class);
        return csvFields.stream()
                .map(Field::getName)
                .toArray(String[]::new);
    }

    public static FlatFileHeaderCallback getHeaderCallback(Class<?> type) {
        return writer -> {
            final Set<Field> csvFields = getAnnotatedFields(type, CSV.class);
            final String header = csvFields.stream()
                    .map(Field::getName)
                    .collect(Collectors.joining(DELIMITER));
            writer.write(header);
        };
    }

    private static Set<Field> getAnnotatedFields(Class<?> type, Class<? extends Annotation> annotationType) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }

        final Set<Field> annotatedFields = new LinkedHashSet<>();
        for (Field field : type.getDeclaredFields()) {
            if (field.isAnnotationPresent(annotationType)) {
                annotatedFields.add(field);
            }
        }
        return annotatedFields;
    }

    private CSVUtils() {
    }
}
