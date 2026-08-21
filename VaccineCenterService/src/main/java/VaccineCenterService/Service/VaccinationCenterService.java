package VaccineCenterService.Service;

import VaccineCenterService.DTOs.RequestDtos.CenterUpdateRequestDto;
import VaccineCenterService.DTOs.ResponseDtos.CenterResponseDto;
import VaccineCenterService.Entity.VaccinationCenter;
import VaccineCenterService.HnadleExceptions.VaccinationCenterNotFoundException;
import VaccineCenterService.Repository.VaccinationCenterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class VaccinationCenterService {

    @Autowired
    private VaccinationCenterRepository vaccinationCenterRepository;

    public CenterResponseDto mapToDto(VaccinationCenter center){
        CenterResponseDto dto=new CenterResponseDto();

        dto.setId((center.getId()));
        dto.setCentreName(center.getCentreName());
        dto.setAddress(center.getAddress()==null? "":center.getAddress());
        dto.setOpeningTime(center.getOpeningTime());
        dto.setClosingTime(center.getClosingTime());
        dto.setDoseCapacity(center.getDoseCapacity());
        return dto;
    }


    public CenterResponseDto addVaccinationCenter(VaccinationCenter vaccinationCenter) {
        if (vaccinationCenter.getAddress() == null ||
                vaccinationCenter.getAddress().trim().isEmpty()) {
            throw new VaccinationCenterNotFoundException
                    ("Vaccination Center address cannot be empty!");
        }

        if (vaccinationCenter.getDoseCapacity() < 1) {
            throw new RuntimeException("Dose capacity must be greater than 0!");
        }

        VaccinationCenter savedCenter = vaccinationCenterRepository.save(vaccinationCenter);
        return mapToDto(savedCenter);
    }

    // GET ALL VACCINATION CENTERS
    public List<VaccinationCenter> getAllVaccinationCenters() {
        return vaccinationCenterRepository.findAll();
    }

    // GET CENTER BY ID (Used for inter-service calls by Doctor Service / Appointment Service)
    public VaccinationCenter getCenterById(Long centerId) {
        return vaccinationCenterRepository.findById(centerId)
                .orElseThrow(() ->
                        new VaccinationCenterNotFoundException
                                ("Vaccination Center not found with ID: " + centerId));
    }


    public CenterResponseDto updateCenter(Long id, CenterUpdateRequestDto dto){
        VaccinationCenter center=vaccinationCenterRepository.findById(id)
                .orElseThrow(()-> new VaccinationCenterNotFoundException("Vaccine Center Not Found with Id : "+id));

        center.setCentreName(dto.getCentreName());
        center.setAddress(dto.getAddress());
        center.setOpeningTime(dto.getOpeningTime());
        center.setClosingTime(dto.getClosingTime());
        center.setDoseCapacity(dto.getDoseCapacity());
        return mapToDto(center);
    }

    public void deleteVaccineCenter(Long id){
        VaccinationCenter center=vaccinationCenterRepository.findById(id).orElseThrow(
                ()-> new VaccinationCenterNotFoundException("Vaccine Center Not Found with Id : "+id));

        vaccinationCenterRepository.delete(center);
    }

}
