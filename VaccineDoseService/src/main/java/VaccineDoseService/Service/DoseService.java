package VaccineDoseService.Service;

import VaccineDoseService.DTOs.*;
import VaccineDoseService.Entity.Dose;
import VaccineDoseService.ExceptionHandler.DoseLimitExceededException;
import VaccineDoseService.ExceptionHandler.DoseNotFoundException;
import VaccineDoseService.ExceptionHandler.InvalidDoseRequestException;
import VaccineDoseService.ExceptionHandler.UserNotFoundException;
import VaccineDoseService.FeignClient.*;
import VaccineDoseService.Repository.DoseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DoseService {

    @Autowired
    private DoseRepository doseRepository;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private CenterFeignClient centerFeignClient;

    @Autowired
    private VaccineFeignClient vaccineFeignClient;

    @Autowired
    private VialFeignClient vialFeignClient;

    // 1. ADMINISTER DOSE VIA USER ID OR MOBILE NUMBER
    public DoseResponseDto takeDose(DoseReqDto req) {
        UserDto userDto = null;
        if (req.getUserId() != null) {
            try {
                userDto = userFeignClient.getUserById(req.getUserId());
            } catch (Exception e) {
                System.out.println("User fetch by ID failed: " + e.getMessage());
            }
        }

        if (userDto == null && req.getMobileNo() != null && !req.getMobileNo().trim().isEmpty()) {
            try {
                userDto = userFeignClient.getUserByMobile(req.getMobileNo().trim());
            } catch (Exception e) {
                System.out.println("User fetch by Mobile failed: " + e.getMessage());
            }
        }

        if (userDto == null) {
            throw new UserNotFoundException("No user found with provided ID or mobile number!");
        }

        // Calculate Dose Number (If 0 previous doses -> Dose 1, If 1 previous dose -> Dose 2)
        long previousDosesCount = doseRepository.countByUserId(userDto.getId());
        if (previousDosesCount >= 2) {
            throw new DoseLimitExceededException("User " + userDto.getName() + " has already received all required doses (Dose 1 & Dose 2)!");
        }
        int currentDoseNo = (int) previousDosesCount + 1;


        // Fetch Doctor details if provided
        String doctorName = "N/A";
        Long centerId = null;
        if (req.getDoctorId() != null) {
            try {
                DoctorDto doctorDto = doctorFeignClient.getDoctorById(req.getDoctorId());
                if (doctorDto != null) {
                    doctorName = "Dr. " + doctorDto.getName();
                    centerId = doctorDto.getCenterId();
                }
            } catch (Exception e) {
                doctorName = "Doctor ID #" + req.getDoctorId();
            }
        }

        // Fetch Center details if centerId is present
        String centerName = "Authorized Vaccination Center";
        if (centerId != null) {
            try {
                CenterDto centerDto = centerFeignClient.getCenterById(centerId);
                if (centerDto != null) {
                    centerName = centerDto.getCentreName();
                }
            } catch (Exception e) {
                centerName = "Center ID #" + centerId;
            }
        }

        // Fetch Vaccine details
        String vaccineName = "COVID-19 Vaccine";
        if (req.getVaccineId() != null) {
            try {
                VaccineDto vaccineDto = vaccineFeignClient.getVaccineById(req.getVaccineId());
                if (vaccineDto != null) {
                    vaccineName = vaccineDto.getVaccineName();
                }
            } catch (Exception e) {
                vaccineName = "Vaccine ID #" + req.getVaccineId();
            }
        }

        // Deduct dose from Vial stock if vialNumber is provided
        if (req.getVialNumber() != null && !req.getVialNumber().trim().isEmpty()) {
            try {
                vialFeignClient.consumeDose(req.getVialNumber().trim());
            } catch (Exception e) {
                System.out.println("Vial dose deduction notice: " + e.getMessage());
            }
        }

        // Generate Unique Certificate Reference ID
        String certificateNo = "VAC-CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Create and save Dose entity
        Dose dose = new Dose();
        dose.setUserId(userDto.getId());
        dose.setUserMobileNo(userDto.getMobileNo());
        dose.setUserName(userDto.getName());
        dose.setDoctorId(req.getDoctorId());
        dose.setDoctorName(doctorName);
        dose.setCenterId(centerId);
        dose.setCenterName(centerName);
        dose.setVaccineId(req.getVaccineId());
        dose.setVaccineName(vaccineName);
        dose.setVialNumber(req.getVialNumber());
        dose.setDoseNumber(currentDoseNo);
        dose.setVaccinationDate(LocalDateTime.now());
        dose.setCertificateNo(certificateNo);
        dose.setStatus("COMPLETED");

        Dose savedDose = doseRepository.save(dose);

        // Update User's isVaccinated status to true in userService
        try {
            userFeignClient.updateVaccinationStatus(userDto.getId(), true);
        } catch (Exception e) {
            System.out.println("Failed to update user vaccination status: " + e.getMessage());
        }

        // Prepare Response DTO
        DoseResponseDto response = mapToResponseDto(savedDose);
        response.setMessage("Dose " + currentDoseNo + " successfully administered to " + userDto.getName() + "!");
        return response;
    }

    // 2. GET DOSES BY USER ID
    public List<DoseResponseDto> getDosesByUserId(Long userId) {
        List<Dose> doses = doseRepository.findByUserId(userId);
        if (doses.isEmpty()) {
            throw new DoseNotFoundException("No dose record found for User ID: " + userId);
        }
        return mapToResponseDtoList(doses);
    }

    // 3. GET DOSES BY MOBILE NUMBER
    public List<DoseResponseDto> getDosesByMobile(String mobileNo) {
        List<Dose> doses = doseRepository.findByUserMobileNo(mobileNo);
        if (doses.isEmpty()) {
            throw new DoseNotFoundException("No dose record found for Mobile Number: " + mobileNo);
        }
        return mapToResponseDtoList(doses);
    }


    // 4. GET ALL DOSES
    public List<DoseResponseDto> getAllDoses() {
        List<Dose> doses = doseRepository.findAll();
        return mapToResponseDtoList(doses);
    }

    // Helper mapper
    private DoseResponseDto mapToResponseDto(Dose dose) {
        DoseResponseDto dto = new DoseResponseDto();
        dto.setId(dose.getId());
        dto.setUserId(dose.getUserId());
        dto.setUserName(dose.getUserName());
        dto.setUserMobileNo(dose.getUserMobileNo());
        dto.setDoctorName(dose.getDoctorName());
        dto.setCenterName(dose.getCenterName());
        dto.setVaccineName(dose.getVaccineName());
        dto.setVialNumber(dose.getVialNumber());
        dto.setDoseNumber(dose.getDoseNumber());
        dto.setVaccinationDate(dose.getVaccinationDate());
        dto.setCertificateNo(dose.getCertificateNo());
        dto.setStatus(dose.getStatus());
        return dto;
    }

    private List<DoseResponseDto> mapToResponseDtoList(List<Dose> doses) {
        List<DoseResponseDto> list = new ArrayList<>();
        for (Dose dose : doses) {
            list.add(mapToResponseDto(dose));
        }
        return list;
    }
}
