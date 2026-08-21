package VaccineDoctorService.Service;

import VaccineDoctorService.DTOs.AssociateDocDto;
import VaccineDoctorService.DTOs.DoctorResponseDto;
import VaccineDoctorService.DTOs.VaccinationCenterDto;
import VaccineDoctorService.Entity.Doctor;
import VaccineDoctorService.ExceptionHandler.DoctorNotFoundException;
import VaccineDoctorService.FeingClient.CenterFeignClient;
import VaccineDoctorService.Repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired(required = true)
    private CenterFeignClient centerFeignClient;


    public DoctorResponseDto  mapToDto(Doctor doctor){
        DoctorResponseDto res=new DoctorResponseDto();
        res.setDocId(doctor.getDocId());
        res.setEmail(doctor.getEmail());
        res.setName(doctor.getName());
        res.setAge(doctor.getAge());
        res.setGender(doctor.getGender());
        res.setCenterId(doctor.getCenterId());
        return  res;

    }


    //associate doctor with center
    public String associateDoctor(AssociateDocDto associateDocDto) {
        Doctor doctor = doctorRepository.findById(associateDocDto.getDocId())
                .orElseThrow(() -> new DoctorNotFoundException
                        ("Doctor not found with ID: " + associateDocDto.getDocId()));
        try {
            VaccinationCenterDto centerDto =
                    centerFeignClient.getCenterById(associateDocDto.getCenterId());
            if (centerDto == null) {
                throw new RuntimeException("Center ID is invalid!");
            }
            doctor.setCenterId(centerDto.getId());
            doctorRepository.save(doctor);
            return "Doctor '" + doctor.getName() + "' " +
                    "associated successfully with Vaccination Center: "
                    + centerDto.getCentreName();
        }catch (Exception e) {
            throw new RuntimeException("Failed to associate with Center: " +
                    "Center not found with ID " + associateDocDto.getCenterId());
        }
    }


    // Add Doctor
    public DoctorResponseDto addDoctor(Doctor doctor) {
        if (doctor.getEmail() == null || doctor.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Email id is mandatory!");
        }
        if (doctorRepository.findByEmail(doctor.getEmail()).isPresent()) {
            throw new RuntimeException("Doctor with this emailId already exists!");
        }
        Doctor res=doctorRepository.save(doctor);
        return mapToDto(res);
    }



    // GET ALL DOCTORS
    public List<DoctorResponseDto> getAllDoctors() {
        List<Doctor> list=doctorRepository.findAll();
        List<DoctorResponseDto> responseList=new ArrayList<>();
        for(Doctor doctor: list){
            DoctorResponseDto res=mapToDto(doctor);
            responseList.add(res);
        }
        return responseList;
    }

    // GET DOCTOR BY ID
    public DoctorResponseDto getDoctorById(Long id) {
        Doctor res=doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor not found with ID: " + id));

        return mapToDto(res);
    }

    public void deleteById(Long id){
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException
                        ("Doctor not found with ID: " + id));
        doctorRepository.delete(doctor);
    }



}
