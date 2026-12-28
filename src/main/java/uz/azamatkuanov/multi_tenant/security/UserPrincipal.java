package uz.azamatkuanov.multi_tenant.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.model.enums.Role;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final Long companyId;
    private final String username;
    private final String password;
    private final Role role;
    private final boolean active;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.companyId = user.getCompany() != null ? user.getCompany().getId() : null;
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.role = user.getRole();
        this.active = user.isActive() && !user.isDeleted();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return active; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return active; }
}