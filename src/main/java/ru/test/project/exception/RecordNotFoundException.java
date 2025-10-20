package ru.test.project.exception;

import java.io.Serializable;

public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(Class<?> recordClass, String fieldName, Serializable fieldValue) {
        super(
                "The requested record " + recordClass.getSimpleName() + " with " + fieldName + "=" + fieldValue + " has not been found"
        );
    }
}
