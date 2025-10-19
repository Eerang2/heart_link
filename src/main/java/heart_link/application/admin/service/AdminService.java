package heart_link.application.admin.service;

import heart_link.application.admin.repository.AdminRepository;
import heart_link.application.admin.repository.entity.AdminEntity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AdminEntity authenticate(String email, String password) {
        AdminEntity adminEntity = adminRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 관리자 계정입니다."));

        if (!passwordEncoder.matches(password, adminEntity.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        return adminEntity;
    }
}