package com.github.krashwani.assistflow.annotation.validation.processor;

import com.github.krashwani.assistflow.annotation.validation.ValidEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;

public class EnumValidator implements ConstraintValidator<ValidEnum, Object> {

    private Class<? extends Enum<?>> enumClass;
    private boolean includeNull;

    @Override
    public void initialize(ValidEnum annotation) {
        this.enumClass = annotation.enumClass();
        this.includeNull = annotation.includeNull();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return includeNull;

        if (value.getClass().isArray()) {
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                Object element = Array.get(value, i);
                if (!isValidEnum(element)) return false;
            }
            return true;
        }

        if (value instanceof Collection<?>) {
            for (Object element : (Collection<?>) value) {
                if (!isValidEnum(element)) return false;
            }
            return true;
        }

        return isValidEnum(value);
    }

    private boolean isValidEnum(Object value) {
        if (value == null) return includeNull;

        String valueToCheck;

        if (value instanceof Enum<?>) {
            valueToCheck = ((Enum<?>) value).name();
        } else if (value instanceof String) {
            valueToCheck = (String) value;
        } else {
            return false; // unsupported type
        }

        return Arrays.stream(enumClass.getEnumConstants())
                .map(Enum::name)
                .anyMatch(e -> e.equals(valueToCheck));
    }
}
