package VacineAndVialService.Service;

import VacineAndVialService.DTOs.Vaccine_InfoFor_VialDto;
import VacineAndVialService.DTOs.VialResponseDto;
import VacineAndVialService.Entity.Vaccine;
import VacineAndVialService.Entity.Vial;
import VacineAndVialService.Enum.VialStatus;
import VacineAndVialService.HandlingException.ResourceAlreadyExist;
import VacineAndVialService.HandlingException.VialNotFoundException;
import VacineAndVialService.Repository.VaccineRepository;
import VacineAndVialService.Repository.VialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VialService {


    @Autowired
    private VialRepository vialRepository;

    @Autowired
    private VaccineRepository vaccineRepository;


    public VialResponseDto mapToVialScanDto(Vial vial) {
        VialResponseDto dto = new VialResponseDto();
        dto.setId(vial.getId());
        dto.setVialNumber(vial.getVialNumber());
        dto.setRemainingDoses(vial.getRemainingDoses());
        dto.setStatus(vial.getStatus());

        if (vial.getVaccine() != null) {
            Vaccine_InfoFor_VialDto vInfo = new Vaccine_InfoFor_VialDto();
            vInfo.setVaccineId(vial.getVaccine().getId());
            vInfo.setVaccineName(vial.getVaccine().getVaccineName());
            vInfo.setManufacturer(vial.getVaccine().getManufacturer());
            vInfo.setDosesRequired(vial.getVaccine().getDosesRequired());
            vInfo.setAgeRange(vial.getVaccine().getAgeRange());
            vInfo.setPrice(vial.getVaccine().getPrice());
            vInfo.setBatchNumber(vial.getVaccine().getBatchNumber());
            vInfo.setTotalBatchCapacity(vial.getVaccine().getTotalBatchCapacity());
            vInfo.setDosesPerVial(vial.getVaccine().getDosesPerVial());
            vInfo.setEntryDate(vial.getVaccine().getEntryDate());
            vInfo.setExpiryDate(vial.getVaccine().getExpiryDate());

            dto.setVaccineInfo(vInfo);
        }

        return dto;
    }


    public String manuallyAddVials(Long vaccineId, Long numberOfVials) {

        Vaccine vaccine = vaccineRepository.findById(vaccineId)
                .orElseThrow(() -> new VialNotFoundException
                        ("Vial Not Found with this Vaccine ID: " + vaccineId));

        if (numberOfVials < 1) {
            throw new RuntimeException("Number of vials must be at least 1!");
        }


        // 2. Check how many vials already exist for this vaccine batch (to continue sequence numbering)
        long existingVialsCount = vialRepository.countByVaccineId(vaccineId);
        List<Vial> newlyCreatedVials = new ArrayList<>();

        for (int i = 1; i <= numberOfVials; i++) {
            long vialSequenceNumber = existingVialsCount + i;
            Vial vial = new Vial();

            // Generate Unique Barcode String: E.g., BATCH101-VIAL-001, BATCH101-VIAL-002
            String uniqueBarcode = vaccine.getBatchNumber() + "-VIAL-" + String.format("%03d", vialSequenceNumber);
            vial.setVialNumber(uniqueBarcode);

            // Set Doses per vial (Uses dosesPerVial from Vaccine entity, default 10 if not specified)
            Long dosesPerVial = vaccine.getDosesPerVial() > 0 ? vaccine.getDosesPerVial() : 10;
            vial.setRemainingDoses(dosesPerVial);

            vial.setStatus(VialStatus.AVAILABLE);
            vial.setVaccine(vaccine);
            newlyCreatedVials.add(vial);
        }


        vialRepository.saveAll(newlyCreatedVials);

        return numberOfVials + " Vials (Total " + (numberOfVials * vaccine.getDosesPerVial())
                + " Doses) successfully added to Vaccine Batch: " + vaccine.getBatchNumber();
    }

    //fetch Vial By Vial Number
    public Vial scanVialByNumber(String vialNumber) {

        if (vialNumber == null || vialNumber.trim().isEmpty()) {
            throw new RuntimeException("Vial number / Barcode cannot be empty!");
        }
        String cleanVialNumber = vialNumber.trim();

        // Database me ignore case search (e.g. batch-01-vial-001 -> BATCH-01-VIAL-001)
        return vialRepository.findByVialNumberIgnoreCase(cleanVialNumber)
                .orElseThrow(() -> new VialNotFoundException("Vial not found with Barcode/Tracking Number: " + cleanVialNumber));
    }




    // 💉 2. CONSUME 1 DOSE FROM VIAL (Vial se 1 dose kam karna/nikalna)
    public String consumeDoseFromVial(String vialNumber) {
        Vial vial = scanVialByNumber(vialNumber);

        // Check 1: Vial status check
        if (vial.getStatus() == VialStatus.EXHAUSTED) {
            throw new ResourceAlreadyExist("Vial already EXHAUSTED is No doses left With this VialNumber : " + vialNumber);
        }

        if (vial.getStatus() == VialStatus.EXPIRED) {
            throw new RuntimeException("This Vial " + vialNumber + " is EXPIRED! Cannot use for vaccination.");
        }

        // Check 2: Remaining doses check
        if (vial.getRemainingDoses() <= 0) {
            vial.setStatus(VialStatus.EXHAUSTED);
            vialRepository.save(vial);
            throw new RuntimeException("No remaining doses in this vial!");
        }

        // Dose Nikalna (Decrement by 1)
        Long updatedDoses = vial.getRemainingDoses() - 1;
        vial.setRemainingDoses(updatedDoses);

        // Agar saare doses khatam ho gaye, toh Status AVAILABLE se EXHAUSTED ho jayega
        if (updatedDoses == 0) {
            vial.setStatus(VialStatus.EXHAUSTED);
        }
        vialRepository.save(vial);

        return "1 Dose successfully administered from Vial '" + vialNumber
                + "'. Remaining doses: "
                + updatedDoses + "/" + vial.getVaccine().getDosesPerVial();
    }

    public void deleteById(String vialNumber){
        Vial vial=vialRepository.findByVialNumberIgnoreCase(vialNumber).orElseThrow(()->
                new VialNotFoundException("Vial Not Found with this Vial Number : "+vialNumber));
        vialRepository.delete(vial);
    }



    public List<VialResponseDto> getAllVials(){
        List<Vial> vials=vialRepository.findAll();
        List<VialResponseDto> responseDtos=new ArrayList<>();
        for(Vial vial : vials){
            VialResponseDto list=mapToVialScanDto(vial);
            responseDtos.add(list);
        }
        return responseDtos;
    }


}
