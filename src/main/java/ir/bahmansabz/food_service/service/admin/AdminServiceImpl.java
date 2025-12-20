package ir.bahmansabz.food_service.service.admin;

import ir.bahmansabz.food_service.model.Admin;
import ir.bahmansabz.food_service.repository.AdminRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;

    @Override
    public Admin save(Admin admin) {
        admin.setRegistrationDate(LocalDateTime.now());
        return adminRepository.save(admin);
    }

    @Override
    public long count() {
        return adminRepository.count();
    }

    @Override
    public void deleteAll() {
        adminRepository.deleteAll();
    }
}

