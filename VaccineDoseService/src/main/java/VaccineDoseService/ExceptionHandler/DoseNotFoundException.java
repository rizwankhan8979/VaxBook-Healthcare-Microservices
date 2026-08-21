package VaccineDoseService.ExceptionHandler;

public class DoseNotFoundException extends RuntimeException {
    public DoseNotFoundException(String message) {
        super(message);
    }
}
