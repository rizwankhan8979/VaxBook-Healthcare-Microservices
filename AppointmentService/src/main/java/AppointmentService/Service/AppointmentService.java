package AppointmentService.Service;

import AppointmentService.DTOs.*;
import AppointmentService.Entity.Appointment;
import AppointmentService.FeignClient.*;
import AppointmentService.HandlerException.AppointmentNotFoundException;
import AppointmentService.HandlerException.DoctorNotFoundException;
import AppointmentService.HandlerException.VaccineNotFoundException;
import AppointmentService.Repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private VaccineFeignClient vaccineFeignClient;

    @Autowired
    private CenterFeignClient centerFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private NotificationFeignClient notificationFeignClient;

    // BOOK APPOINTMENT
    public String bookAppointment(AppointmentReqDto dto) {

        // 1. Verify Doctor ID via doctor-service
        DoctorDto doctorDto = doctorFeignClient.getDoctorById(dto.getDocId());
        if (doctorDto == null) {
            throw new DoctorNotFoundException("Doctor not found with ID: " + dto.getDocId());
        }

        // 2. Verify Vaccine ID via inventory-service
        VaccineDto vaccineDto = vaccineFeignClient.getVaccineById(dto.getVaccineId());
        if (vaccineDto == null) {
            throw new VaccineNotFoundException("Vaccine not found with ID: " + dto.getVaccineId());
        }

        // 3. Fetch Vaccination Center via center-service using doctor's centerId
        Long centerId = doctorDto.getCenterId();

        CenterDto centerDto = null;
        if (centerId != null) {
            try {
                centerDto = centerFeignClient.getCenterById(centerId);
            } catch (Exception e) {
                System.out.println("Center info fetch failed: " + e.getMessage());
            }
        }

        // 4. Save Appointment
        Appointment appointment = new Appointment();
        appointment.setUserId(dto.getUserId());
        appointment.setDoctorId(dto.getDocId());
        appointment.setVaccineId(dto.getVaccineId());
        appointment.setCenterId(centerId);
        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setStatus("Confirmed");
        Appointment savedApp = appointmentRepository.save(appointment);

        String centerName = centerDto != null ? centerDto.getCentreName() : "Authorized Center";
        String centerAddress = centerDto != null && centerDto.getAddress() != null ? centerDto.getAddress() : "Authorized Location";

        // 5. Send Appointment Confirmation Email via NotificationService
        try {
            UserDto userDto = userFeignClient.getUserById(dto.getUserId());
            if (userDto != null && userDto.getEmail() != null) {
                SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd");
                String formattedDate = dto.getAppointmentDate() != null ? dateFormatter.format(dto.getAppointmentDate()) : "N/A";
                String formattedTime = dto.getAppointmentTime() != null ? dto.getAppointmentTime().toString() : "N/A";

                AppointmentEmailDto emailDto = new AppointmentEmailDto();
                emailDto.setEmail(userDto.getEmail());
                emailDto.setName(userDto.getName() != null ? userDto.getName() : "User");
                emailDto.setAppointmentId(savedApp.getId());
                emailDto.setVaccineName(vaccineDto.getVaccineName());
                emailDto.setDoctorName("Dr. " + doctorDto.getName());
                emailDto.setCenterName(centerName);
                emailDto.setCenterAddress(centerAddress);
                emailDto.setAppointmentDate(formattedDate);
                emailDto.setAppointmentTime(formattedTime);

                notificationFeignClient.sendAppointmentMessage(emailDto);
            }
        } catch (Exception e) {
            System.out.println("Appointment email notification notice: " + e.getMessage());
        }

        return "Appointment booked successfully for Doctor Dr. " + doctorDto.getName()
                + " (" + vaccineDto.getVaccineName() + ") at " + centerName + "! Confirmation email sent.";

    }



    // 2. GET MY BOOKINGS BY USER ID
    public List<Map<String, Object>> getMyBookings(Long userId) {
        List<Appointment> appointments = appointmentRepository.findByUserId(userId);
        return formatAppointmentsResponse(appointments);
    }


    // 3. GET ALL BOOKINGS (For Admin Dashboard)
    public List<Map<String, Object>> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return formatAppointmentsResponse(appointments);
    }


    //GET BOOKINGS BY DOCTOR ID
    public List<Map<String, Object>> getAppointmentsByDoctorId(Long doctorId) {
        List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId);
        return formatAppointmentsResponse(appointments);
    }


    //DELETE APPOINTMENT
    public String cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + appointmentId));
        appointmentRepository.delete(appointment);
        return "Appointment ID #" + appointmentId + " cancelled and deleted successfully!";
    }


    //HELPER METHOD
    private List<Map<String, Object>> formatAppointmentsResponse(List<Appointment> appointments) {

        List<Map<String, Object>> resultList = new ArrayList<>();
        SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd");

        for (Appointment app : appointments) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("userId", app.getUserId());
            // Fetch Doctor details dynamically via OpenFeign
            try {
                DoctorDto docDto = doctorFeignClient.getDoctorById(app.getDoctorId());
                map.put("doctorName", docDto != null ? "Dr. " + docDto.getName() : "Doctor ID #" + app.getDoctorId());
            } catch (Exception e) {
                map.put("doctorName", "Doctor ID #" + app.getDoctorId());
            }

            // Fetch Vaccine details dynamically via OpenFeign
            try {
                VaccineDto vaccineDto = vaccineFeignClient.getVaccineById(app.getVaccineId());
                map.put("vaccineName", vaccineDto != null ? vaccineDto.getVaccineName() : "Vaccine ID #" + app.getVaccineId());
            } catch (Exception e) {
                map.put("vaccineName", "Vaccine ID #" + app.getVaccineId());
            }

            // Fetch Center details dynamically via OpenFeign
            if (app.getCenterId() != null) {
                try {
                    CenterDto centerDto = centerFeignClient.getCenterById(app.getCenterId());
                    if (centerDto != null) {
                        map.put("centerName", centerDto.getCentreName());
                        map.put("centerAddress", centerDto.getAddress());
                    }
                } catch (Exception e) {
                    map.put("centerName", "Center ID #" + app.getCenterId());
                    map.put("centerAddress", "N/A");
                }
            } else {
                map.put("centerName", "N/A");
                map.put("centerAddress", "N/A");
            }
            map.put("date", app.getAppointmentDate() != null ? dateFormatter.format(app.getAppointmentDate()) : "N/A");
            map.put("time", app.getAppointmentTime() != null ? app.getAppointmentTime().toString() : "N/A");
            map.put("status", app.getStatus());
            resultList.add(map);
        }
        Collections.reverse(resultList); // Show latest bookings first
        return resultList;
    }



    //    // GET MY BOOKINGS BY USER ID
//    public List<Map<String, Object>> getMyBookings(Long userId) {
//
//        //here find appointment fron userid
//        List<Appointment> appointments = appointmentRepository.findByUserId(userId);
//
//        //here declare hashmap for the store booking data
//        List<Map<String, Object>> resultList = new ArrayList<>();
//
//
//        //this object use for date in simple formate
//        SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd");
//
//
//        for (Appointment app : appointments) {
//
//            Map<String, Object> map = new HashMap<>();
//            map.put("id", app.getId());
//            map.put("userId", app.getUserId());
//
//            // Fetch Doctor details dynamically via OpenFeign
//            DoctorDto docDto = doctorFeignClient.getDoctorById(app.getDoctorId());
//            map.put("doctorName", docDto != null ? "Dr. "
//                    + docDto.getName() : "Doctor ID #" + app.getDoctorId());
//
//
//            // Fetch Vaccine details dynamically via OpenFeign
//            VaccineDto vaccineDto = vaccineFeignClient.getVaccineById(app.getVaccineId());
//            map.put("vaccineName", vaccineDto != null ?
//                    vaccineDto.getVaccineName() : "Vaccine ID #" + app.getVaccineId());
//
//
//            // Fetch Center details dynamically via OpenFeign
//            if (app.getCenterId() != null) {
//                CenterDto centerDto = centerFeignClient.getCenterById(app.getCenterId());
//                if (centerDto != null) {
//                    map.put("centerName", centerDto.getCentreName());
//                    map.put("centerAddress", centerDto.getAddress());
//                }
//            }
//            map.put("date", app.getAppointmentDate() != null ? dateFormatter.format(app.getAppointmentDate()) : "N/A");
//            map.put("time", app.getAppointmentTime() != null ? app.getAppointmentTime().toString() : "N/A");
//            map.put("status", app.getStatus());
//            resultList.add(map);
//        }
//        Collections.reverse(resultList); // Show latest bookings first
//        return resultList;
//    }



}
