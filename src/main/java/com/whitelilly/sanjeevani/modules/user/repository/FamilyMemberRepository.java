package com.whitelilly.sanjeevani.modules.user.repository;

import com.whitelilly.sanjeevani.modules.user.model.entity.FamilyMember;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Long> {
    List<FamilyMember> findByPatient(Patient patient);
    boolean existsByPatientAndUser(Patient patient, User user);
}