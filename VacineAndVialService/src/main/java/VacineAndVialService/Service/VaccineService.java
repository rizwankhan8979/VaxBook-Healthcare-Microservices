package VacineAndVialService.Service;

import VacineAndVialService.DTOs.DoctorDto;
import VacineAndVialService.DTOs.VaccineResponseDto;
import VacineAndVialService.DTOs.Vial_InfoFor_VaccineDto;
import VacineAndVialService.Entity.Vaccine;
import VacineAndVialService.FeignClient.DoctorFeignClient;
import VacineAndVialService.HandlingException.ResourceAlreadyExist;
import VacineAndVialService.HandlingException.VaccineNotFoundException;
import VacineAndVialService.Repository.VaccineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VaccineService {

    @Autowired
    private VaccineRepository vaccineRepository;

    @Autowired
    private DoctorFeignClient doctorFeignClient;




    public VaccineResponseDto mapToVaccineResponseDto(Vaccine vaccine,
                                                      DoctorDto doctorDto) {

        VaccineResponseDto dto = new VaccineResponseDto();

        dto.setId(vaccine.getId());
        dto.setVaccineName(vaccine.getVaccineName());
        dto.setManufacturer(vaccine.getManufacturer());
        dto.setDosesRequired(vaccine.getDosesRequired());
        dto.setAgeRange(vaccine.getAgeRange());
        dto.setPrice(vaccine.getPrice());
        dto.setBatchNumber(vaccine.getBatchNumber());
        dto.setTotalBatchCapacity(vaccine.getTotalBatchCapacity());
        dto.setDosesPerVial(vaccine.getDosesPerVial());
        dto.setEntryDate(vaccine.getEntryDate());
        dto.setExpiryDate(vaccine.getExpiryDate());
        dto.setStatus(vaccine.getStatus());
        dto.setImageUrl(vaccine.getImageUrl());
        dto.setDescription(vaccine.getDescription());

        // Doctor info mapping from Doctor Microservice via OpenFeign
        dto.setDoctorId(vaccine.getDoctorId());
        if (doctorDto != null) {
            dto.setDoctorName("Dr. " + doctorDto.getName());
        } else {
            dto.setDoctorName("Unassigned");
        }



        // Convert Vials entity list to VialResponseDto list
        if (vaccine.getVials() != null) {

            List<Vial_InfoFor_VaccineDto> vialDtos = vaccine.getVials().stream()
                    .map(vial -> {
                Vial_InfoFor_VaccineDto vDto = new Vial_InfoFor_VaccineDto();
                vDto.setId(vial.getId());
                vDto.setVialNumber(vial.getVialNumber());
                vDto.setRemainingDoses(vial.getRemainingDoses());
                vDto.setStatus(vial.getStatus());
                return vDto;
            }).collect(Collectors.toList());

            dto.setVials(vialDtos);
            dto.setTotalVialsCount(vialDtos.size());
        }

        return dto;
    }


    public VaccineResponseDto addVaccine(Vaccine vaccine) {
        if (vaccine.getBatchNumber() == null ||
                vaccine.getBatchNumber().trim().isEmpty()) {
            throw new RuntimeException("Batch Number is mandatory for Vaccine!");
        }

        if(vaccineRepository.findByBatchNumber(vaccine.getBatchNumber().trim()).isPresent()) {
            throw new ResourceAlreadyExist("Vaccin already exists! with This Batch Number '"
                    + vaccine.getBatchNumber());
        }

        Vaccine savedVaccine = vaccineRepository.save(vaccine);

        // Doctor information get from Doctor Microservice
        DoctorDto doctorDto = null;
        if (savedVaccine.getDoctorId() != null) {
            doctorDto = doctorFeignClient.getDoctorById(savedVaccine.getDoctorId());
        }

        return mapToVaccineResponseDto(savedVaccine, doctorDto);
    }



    // 2. ASSOCIATE VACCINE WITH DOCTOR (Inter-service OpenFeign Call to doctor-service)
    public String associateVaccineWithDoctor(Long vaccineId, Long doctorId) {
        Vaccine vaccine = vaccineRepository.findById(vaccineId)
                .orElseThrow(() ->
                        new VaccineNotFoundException("Vaccine not found with ID: " + vaccineId));

        // Verify Doctor ID exists in Doctor Microservice via OpenFeign
            DoctorDto doctorDto = doctorFeignClient.getDoctorById(doctorId);
            if (doctorDto == null) {
                throw new RuntimeException("Doctor ID is invalid!");
            }

            vaccine.setDoctorId(doctorId);
            vaccineRepository.save(vaccine);

            return "Vaccine '" + vaccine.getVaccineName() + "' (Batch: " + vaccine.getBatchNumber()
                    + ") successfully associated with Doctor: Dr. " + doctorDto.getName();
    }



    public List<VaccineResponseDto> getAllVaccines() {
         List<Vaccine> list=vaccineRepository.findAll();

         List<VaccineResponseDto> response=new ArrayList<>();

         for(Vaccine vaccine: list){
             DoctorDto doctorDto = null;
             if (vaccine.getDoctorId() != null) {
                 try {
                     doctorDto = doctorFeignClient.getDoctorById(vaccine.getDoctorId());
                 } catch (Exception e) {
                     System.out.println("Doctor info fetch notice: " + e.getMessage());
                 }
             }
             VaccineResponseDto res=mapToVaccineResponseDto(vaccine, doctorDto);
             response.add(res);
         }

        return response;
    }


    public VaccineResponseDto getVaccineById(Long id) {
        Vaccine vaccine=vaccineRepository.findById(id)
                .orElseThrow(() -> new VaccineNotFoundException("Vaccine not found with ID: " + id));


        DoctorDto doctorDto = null;
        if (vaccine.getDoctorId() != null) {
            doctorDto = doctorFeignClient.getDoctorById(vaccine.getDoctorId());
        }

        return  mapToVaccineResponseDto(vaccine, doctorDto);
    }

    public List<VaccineResponseDto> getVaccinesByDoctorId(Long doctorId) {
        List<Vaccine> vaccines = vaccineRepository.findByDoctorId(doctorId);
        List<VaccineResponseDto> response = new ArrayList<>();
        for (Vaccine vaccine : vaccines) {

            DoctorDto doctorDto = null;

            if (vaccine.getDoctorId() != null) {
                doctorDto = doctorFeignClient
                        .getDoctorById(vaccine.getDoctorId());
            }
            VaccineResponseDto dto =
                    mapToVaccineResponseDto(vaccine, doctorDto);
            response.add(dto);
        }
        return response;
    }


    public String updateVaccine(Long id, Vaccine vaccine) {
        Vaccine existingVaccine = vaccineRepository.findById(id)
                .orElseThrow(() ->
                        new VaccineNotFoundException("Vaccine not found with ID: " + id));

        if (vaccine.getVaccineName() != null) {
            existingVaccine.setVaccineName(vaccine.getVaccineName());
        }
        if (vaccine.getManufacturer() != null) {
            existingVaccine.setManufacturer(vaccine.getManufacturer());
        }
        if (vaccine.getDosesRequired() > 0) {
            existingVaccine.setDosesRequired(vaccine.getDosesRequired());
        }
        if (vaccine.getPrice() >= 0) {
            existingVaccine.setPrice(vaccine.getPrice());
        }
        if (vaccine.getAgeRange() != null) {
            existingVaccine.setAgeRange(vaccine.getAgeRange());
        }
        if (vaccine.getExpiryDate() != null) {
            existingVaccine.setExpiryDate(vaccine.getExpiryDate());
        }
        if (vaccine.getStatus() != null) {
            existingVaccine.setStatus(vaccine.getStatus());
        }
        vaccineRepository.save(existingVaccine);
        return "Vaccine ID " + id + " updated successfully!";
    }


    public void deletebyId(Long id){

        Vaccine vaccine=vaccineRepository.findById(id).orElseThrow(()->
                new VaccineNotFoundException("Vaccine Not Found With ID :"+id));
        vaccineRepository.delete(vaccine);


    }


}
