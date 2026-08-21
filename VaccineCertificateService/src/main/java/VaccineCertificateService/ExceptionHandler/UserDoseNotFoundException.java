package VaccineCertificateService.ExceptionHandler;

public class UserDoseNotFoundException extends RuntimeException {
    public UserDoseNotFoundException(String message) {
        super(message);
    }
}
