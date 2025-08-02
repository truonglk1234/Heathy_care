package com.group1.project.swp_project.repository;

import com.group1.project.swp_project.entity.ConsultantProfessionalInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConsultantProfessionalInfoRepository extends JpaRepository<ConsultantProfessionalInfo, Long> {
    Optional<ConsultantProfessionalInfo> findByUser_Id(Long userId);
}
