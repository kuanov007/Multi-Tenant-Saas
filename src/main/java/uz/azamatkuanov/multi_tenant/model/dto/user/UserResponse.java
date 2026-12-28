package uz.azamatkuanov.multi_tenant.model.dto.user;

import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.model.enums.Role;

public record UserResponse(
        Long id,
        Long companyId,
        String fullName,
        String username,
        Role role,
        boolean active
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getCompany() != null ? user.getCompany().getId() : null,
                user.getFullName(),
                user.getUsername(),
                user.getRole(),
                user.isActive()
        );
    }
}