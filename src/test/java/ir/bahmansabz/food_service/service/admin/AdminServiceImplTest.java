package ir.bahmansabz.food_service.service.admin;

import ir.bahmansabz.food_service.model.Admin;
import ir.bahmansabz.food_service.repository.AdminRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private AdminServiceImpl adminService;

    private Admin admin;

    @BeforeEach
    void setUp() {
        admin = new Admin();
    }

    @Test
    void save_shouldSetRegistrationDate_andSaveAdmin() {
        when(adminRepository.save(any(Admin.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Admin savedAdmin = adminService.save(admin);

        assertThat(savedAdmin).isNotNull();
        assertThat(savedAdmin.getRegistrationDate()).isNotNull();
        assertThat(savedAdmin.getRegistrationDate())
                .isBeforeOrEqualTo(LocalDateTime.now());

        verify(adminRepository, times(1)).save(admin);
    }

    @Test
    void count_shouldReturnAdminCount() {
        when(adminRepository.count()).thenReturn(5L);

        long count = adminService.count();

        assertThat(count).isEqualTo(5L);
        verify(adminRepository, times(1)).count();
    }
}
