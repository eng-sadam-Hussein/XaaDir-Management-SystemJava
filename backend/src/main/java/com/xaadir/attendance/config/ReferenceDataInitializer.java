package com.xaadir.attendance.config;

import com.xaadir.attendance.domain.entity.Role;
import com.xaadir.attendance.domain.enums.RoleName;
import com.xaadir.attendance.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ReferenceDataInitializer implements ApplicationRunner {
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (RoleName value : RoleName.values()) {
            if (roleRepository.findByNameIgnoreCase(value.name()).isEmpty()) {
                Role role = new Role();
                role.setName(value.name());
                role.setDescription(switch (value) {
                    case ADMIN -> "Full system administration";
                    case ACADEMIC_OFFICER -> "Academic setup, attendance oversight, and reports";
                    case TEACHER -> "Assigned-class attendance operations";
                    case STUDENT -> "Student self-service role reserved for future UI";
                });
                roleRepository.save(role);
            }
        }
    }
}
