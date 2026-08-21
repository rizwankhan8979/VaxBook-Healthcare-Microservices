package VaccineCenterService.HnadleExceptions;

public class VaccinationCenterNotFoundException extends RuntimeException {
    public VaccinationCenterNotFoundException(String message) {
        super(message);
    }
}
