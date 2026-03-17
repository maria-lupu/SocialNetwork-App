package org.example.config.validation;

import org.example.config.domain.Duck;
import org.example.config.Exception.ValidationException;

import java.util.Objects;

public class DuckValidator implements Validator<Duck> {
    @Override
    public void validate(Duck obj) {
        if (obj == null) {
            throw new ValidationException("Duck cannot be null");
        }
        if (obj.getUsername() == null || obj.getUsername().isBlank()) {
            throw new ValidationException("Duck username cannot be null or empty");
        }
        if (!Objects.equals(obj.getType().toString(), "SWIMMING") && !Objects.equals(obj.getType().toString(), "FLYING") && !Objects.equals(obj.getType().toString(), "FLYING_AND_SWIMMING")) {
            throw new ValidationException("Duck type must be one of the following: SWIMMING, FLYING, FLYING_AND_SWIMMING");
        }
        if (obj.getSpeed() < 0) {
            throw new ValidationException("Duck speed cannot be negative");
        }
        if (obj.getEndurance() < 0) {
            throw new ValidationException("Duck endurance cannot be negative");
        }

    }
}