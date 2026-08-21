package notification_service.ExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;
import notification_service.DTOS.ExceptionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OtpNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleOtpNotFoundException
            (OtpNotFoundException exception, HttpServletRequest request){

        ExceptionResponse response=new ExceptionResponse();
        response.setTimestamp(LocalDateTime.now());
        response.setStatus(HttpStatus.NOT_FOUND.value());
        response.setError(HttpStatus.NOT_FOUND.getReasonPhrase());
        response.setMessage(exception.getMessage());
        response.setPath(request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND).
                body(response);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionResponse> handleAnyException
            (Exception exception, HttpServletRequest request){
        ExceptionResponse response=new ExceptionResponse();
        response.setTimestamp(LocalDateTime.now());
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setError(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase());
        response.setMessage(exception.getMessage());
        response.setPath(request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR).
                body(response);


    }
}
