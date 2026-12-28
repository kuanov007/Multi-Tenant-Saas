package uz.azamatkuanov.multi_tenant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.azamatkuanov.multi_tenant.model.dto.company.CompanyResponse;
import uz.azamatkuanov.multi_tenant.model.dto.company.CreateCompanyRequest;
import uz.azamatkuanov.multi_tenant.model.entity.Company;
import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.model.enums.Role;
import uz.azamatkuanov.multi_tenant.repository.CompanyRepository;
import uz.azamatkuanov.multi_tenant.repository.UserRepository;

import java.util.Locale;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public CompanyResponse createCompanyWithOwner(CreateCompanyRequest request) {
        if (userRepository.existsByUsername(request.ownerUsername())) {
            throw new IllegalArgumentException("Bu username band: " + request.ownerUsername());
        }

        Company company = new Company();
        company.setName(request.companyName());
        company.setSlug(createSlug(request.companyName()));
        company.setAddress(request.address());
        company.setLatitude(request.latitude());
        company.setLongitude(request.longitude());
        company.setPhone(request.phone());
        company.setActive(true);
        company.setDeleted(false);
        Company savedCompany = companyRepository.save(company);

        User owner = new User();
        owner.setCompany(savedCompany);
        owner.setFullName(request.ownerFullName());
        owner.setUsername(request.ownerUsername());
        owner.setPassword(passwordEncoder.encode(request.ownerPassword()));
        owner.setRole(Role.OWNER);
        owner.setActive(true);
        owner.setDeleted(false);
        userRepository.save(owner);

        return CompanyResponse.from(savedCompany);
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll().stream()
                .filter(c -> !c.isDeleted())
                .map(CompanyResponse::from)
                .toList();
    }

    private String createSlug(String companyName) {
        String baseSlug = companyName.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (baseSlug.isBlank()) {
            baseSlug = "company";
        }

        baseSlug = baseSlug.substring(0, Math.min(baseSlug.length(), 63))
                .replaceAll("-+$", "");
        return baseSlug + "-" + UUID.randomUUID();
    }
}