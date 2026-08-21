package VaccineDoseService.ExceptionHandler;

public class DoseLimitExceededException extends RuntimeException {
    public DoseLimitExceededException(String message) {
        super(message);
    }
}
