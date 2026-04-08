package com.campus.eventmanager.catalog.user.domain.model.valueobj;

import com.campus.eventmanager.catalog.user.domain.exceptions.InvalidEmailException;
import org.springframework.util.Assert;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
    private static final Pattern PATTERN = Pattern.compile(EMAIL_REGEX);

    public Email {
        Assert.notNull(value, "Email cannot be null");

        if (!PATTERN.matcher(value).matches()) {
            throw new InvalidEmailException("Invalid email format: " + value);
        }
    }
}