package VaccineDoseService.ExceptionHandler;

public class InvalidDoseRequestException extends RuntimeException {
    public InvalidDoseRequestException(String message) {
        super(message);
    }
}
