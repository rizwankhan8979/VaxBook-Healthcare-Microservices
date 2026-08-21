package VacineAndVialService.HandlingException;

public class VialNotFoundException extends RuntimeException {
    public VialNotFoundException(String message) {
        super(message);
    }
}
