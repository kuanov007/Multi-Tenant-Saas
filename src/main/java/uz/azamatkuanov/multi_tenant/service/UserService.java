package uz.azamatkuanov.multi_tenant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.azamatkuanov.multi_tenant.model.dto.user.CreateSellerRequest;
import uz.azamatkuanov.multi_tenant.model.dto.user.UserResponse;
import uz.azamatkuanov.multi_tenant.model.entity.Company;
import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.model.enums.Role;
import uz.azamatkuanov.multi_tenant.repository.CompanyRepository;
import uz.azamatkuanov.multi_tenant.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createSeller(CreateSellerRequest request, Long companyId) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Bu username band: " + request.username());
        }

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Do'kon topilmadi: " + companyId));

        User seller = new User();
        seller.setCompany(company);
        seller.setFullName(request.fullName());
        seller.setUsername(request.username());
        seller.setPassword(passwordEncoder.encode(request.password()));
        seller.setRole(Role.SELLER);
        seller.setActive(true);
        seller.setDeleted(false);

        return UserResponse.from(userRepository.save(seller));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getCompanyUsers(Long companyId) {
        return userRepository.findAllByCompanyIdAndDeletedFalse(companyId).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public void deactivateUser(Long userId, Long companyId) {
        User user = userRepository.findByIdAndCompanyIdAndDeletedFalse(userId, companyId)
                .orElseThrow(() -> new IllegalArgumentException("Foydalanuvchi topilmadi: " + userId));

        user.setActive(false);
        user.setDeleted(true);
        userRepository.save(user);
    }
}