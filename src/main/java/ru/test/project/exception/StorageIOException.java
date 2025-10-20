package ru.test.project.exception;

public class StorageIOException extends RuntimeException {
    public StorageIOException(String message) {
        super(message);
    }
}
