package com.group1.project.swp_project.service;

import com.group1.project.swp_project.dto.ConsultantDetailDTO;
import com.group1.project.swp_project.dto.CreateConsultantRequestDTO;
import com.group1.project.swp_project.entity.*;
import com.group1.project.swp_project.repository.ProfileRepository;
import com.group1.project.swp_project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.group1.project.swp_project.repository.UserStatusRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class ManagerConsultantService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private  ProfileRepository profileRepository;
    @Autowired
    private UserStatusRepository userStatusRepository;

    public List<ConsultantDetailDTO> getAllConsultants() {
        List<Users> consultants = userRepository.findAllConsultantsWithDetails();
        List<ConsultantDetailDTO> result = new ArrayList<>();

        for (Users u : consultants) {
            Profile p = u.getProfile();
            ConsultantProfessionalInfo pi = u.getProfessionalInfo();

            ConsultantDetailDTO dto = new ConsultantDetailDTO();
            dto.setUserId((long) u.getId());
            dto.setFullName(p != null ? p.getFullName() : "");
            dto.setEmail(u.getEmail());
            dto.setPhone(u.getPhone());
            dto.setAddress(p != null ? p.getAddress() : "");
            dto.setGender(p != null
                    ? (p.getGender() ? "Male" : "Female")
                    : "");
            dto.setDateOfBirth(p != null ? p.getDateOfBirth() : null);
            dto.setStatus(u.getStatus() != null ? u.getStatus().getStatusName() : "");

            if (pi != null) {
                dto.setSpecialty(pi.getSpecialty());
                dto.setExperienceYears(pi.getExperienceYears());
                dto.setEducation(pi.getEducation());
                dto.setCertification(pi.getCertification());
                dto.setDescription(pi.getDescription());
            }

            result.add(dto);
        }
        return result;
    }

    public ConsultantDetailDTO getConsultantById(Long userId) {
        Users u = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Consultant not found"));

        Profile p = u.getProfile();
        ConsultantProfessionalInfo pi = u.getProfessionalInfo();

        ConsultantDetailDTO dto = new ConsultantDetailDTO();
        dto.setUserId((long) u.getId());
        dto.setFullName(p != null ? p.getFullName() : "");
        dto.setEmail(u.getEmail());
        dto.setPhone(u.getPhone());
        dto.setAddress(p != null ? p.getAddress() : "");
        dto.setGender(p != null ? (p.getGender() ? "Male" : "Female") : "");
        dto.setDateOfBirth(p != null ? p.getDateOfBirth() : null);
        dto.setStatus(u.getStatus() != null ? u.getStatus().getStatusName() : "");

        if (pi != null) {
            dto.setSpecialty(pi.getSpecialty());
            dto.setExperienceYears(pi.getExperienceYears());
            dto.setEducation(pi.getEducation());
            dto.setCertification(pi.getCertification());
            dto.setDescription(pi.getDescription());
        }
        return dto;
    }


    public Users createConsultant(CreateConsultantRequestDTO req) {

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        Users user = new Users();
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword());
        user.setPhone(req.getPhone());
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        UserStatus status = userStatusRepository.findById(1)
                .orElseThrow(() -> new RuntimeException("Status ID 1 (Active) not found"));
        user.setStatus(status);


        Role consultantRole = new Role();
        consultantRole.setId(3);
        user.setRole(consultantRole);

        user = userRepository.save(user);


        Profile profile = new Profile();
        profile.setUser(user);
        profile.setFullName(req.getFullName());
        profile.setAddress(req.getAddress());
        profile.setDateOfBirth(req.getDateOfBirth());
        profile.setGender(req.getGender());
        profileRepository.save(profile);

        return user;
    }
}
