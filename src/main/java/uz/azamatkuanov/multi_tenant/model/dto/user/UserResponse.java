package uz.azamatkuanov.multi_tenant.model.dto.user;

import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.model.enums.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String username,
        String phone,
        Role role,
        boolean active,
        Long companyId,
        String companyName,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getPhone(),
                user.getRole(),
                user.isActive(),
                user.getCompany() != null ? user.getCompany().getId() : null,
                user.getCompany() != null ? user.getCompany().getName() : null,
                user.getCreatedAt()
        );
    }
}