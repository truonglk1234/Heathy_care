package com.group1.project.swp_project.service;

import com.group1.project.swp_project.dto.ConsultantProfessionalInfoDTO;

import com.group1.project.swp_project.entity.ConsultantProfessionalInfo;
import com.group1.project.swp_project.entity.Users;
import com.group1.project.swp_project.repository.ConsultantProfessionalInfoRepository;
import com.group1.project.swp_project.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConsultantProfessionalInfoService {

    @Autowired
    private ConsultantProfessionalInfoRepository infoRepository;

    @Autowired
    private UserRepository userRepository;

    public ConsultantProfessionalInfoDTO getInfo(Long userId) {
        ConsultantProfessionalInfo info = infoRepository.findByUser_Id(userId)
                .orElse(null);

        if (info == null) return null;

        return new ConsultantProfessionalInfoDTO(
                info.getSpecialty(),
                info.getExperienceYears(),
                info.getDescription(),
                info.getEducation(),
                info.getCertification()
        );
    }

    public ConsultantProfessionalInfoDTO updateInfo(Long userId, ConsultantProfessionalInfoDTO dto) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ConsultantProfessionalInfo info = infoRepository.findByUser_Id(userId)
                .orElse(new ConsultantProfessionalInfo());

        info.setUser(user);
        info.setSpecialty(dto.getSpecialty());
        info.setExperienceYears(dto.getExperienceYears());
        info.setDescription(dto.getDescription());
        info.setEducation(dto.getEducation());
        info.setCertification(dto.getCertification());

        infoRepository.save(info);

        return dto;
    }

    /** Lấy userId từ email trong token */
    public Long getUserIdByEmail(String email) {
        return (long) userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}
