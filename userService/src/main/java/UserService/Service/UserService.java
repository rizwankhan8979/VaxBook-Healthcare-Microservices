package UserService.Service;

import UserService.DTOs.RequestDto.UpdateProfileDto;
import UserService.DTOs.ResponseDto.UserResponseDto;
import UserService.ExceptionHandling.UserNotFoundException;
import UserService.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import UserService.Entity.User;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;


    public UserResponseDto mapToDto(User user){
        UserResponseDto res=new UserResponseDto();
        res.setId(user.getId());
        res.setName(user.getName());
        res.setEmail(user.getEmail());
        res.setAge(user.getAge());
        res.setGender(user.getGender());
        res.setMobileNo(user.getMobileNo());
        res.setVaccinated(user.isVaccinated());
        return res;
    }


    //get profile by Email
    public UserResponseDto getProfile(String email) {
        User user=userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        return mapToDto(user);
    }

    //Update user By Email
    public User updateProfile(String email, UpdateProfileDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (dto.getName() != null) user.setName(dto.getName());
        if (dto.getAge() > 0) user.setAge(dto.getAge());
        if (dto.getGender() != null) user.setGender(dto.getGender());
        if (dto.getMobileNo() != null) user.setMobileNo(dto.getMobileNo());
        return userRepository.save(user);
    }

    //Get All Users
    public List<UserResponseDto> getAllUsers() {
        List<User> users=userRepository.findAll();
        List<UserResponseDto> list=new ArrayList<>();

        for(User user :users){
            UserResponseDto responseDto=mapToDto(user);
            list.add(responseDto);
        }
        return list;
    }


    //delete user By Email
    @Transactional
    public void deleteUser(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("User Not Found.")
                );
        user.getRoles().clear();
        userRepository.delete(user);
    }

    //Get Profile By Mobile
    public UserResponseDto getProfileByMobile(String mobileNo) {
        User user = userRepository.findFirstByMobileNoOrderByIdAsc(mobileNo)
                .orElseThrow(() -> new UserNotFoundException("User not found with mobile: " + mobileNo));
        return mapToDto(user);
    }

    //Update Vaccination Status
    public UserResponseDto updateVaccinationStatus(Long userId, boolean status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        user.setVaccinated(status);
        userRepository.save(user);
        return mapToDto(user);
    }

    //Get Profile By ID
    public UserResponseDto getProfileById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));
        return mapToDto(user);
    }
}

