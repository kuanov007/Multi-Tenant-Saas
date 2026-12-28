package uz.azamatkuanov.multi_tenant.model.dto.company;

import uz.azamatkuanov.multi_tenant.model.entity.Company;

public record CompanyResponse(
        Long id,
        String name,
        String address,
        Double latitude,
        Double longitude,
        String phone,
        boolean active
) {
    public static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getAddress(),
                company.getLatitude(),
                company.getLongitude(),
                company.getPhone(),
                company.isActive()
        );
    }
}