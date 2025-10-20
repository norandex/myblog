package ru.test.project.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class MainExceptionHandler  {

    @ExceptionHandler
    public ResponseEntity<Map<String, String>> handleRecordNotFoundException(final RecordNotFoundException e) {
        Map<String, String> error = Map.of(
                "error", "Entity not found",
                "message", e.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

    }

    @ExceptionHandler
    public ResponseEntity<Map<String, String>> handleStorageException(final StorageException e) {
        Map<String, String> error = Map.of(
                "error", "Storage exception",
                "message", e.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

    }

    @ExceptionHandler
    public ResponseEntity<Map<String, String>> handleStorageIOException(final StorageIOException e) {
        Map<String, String> error = Map.of(
                "error", "Storage IO exception",
                "message", e.getMessage()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);

    }

}
