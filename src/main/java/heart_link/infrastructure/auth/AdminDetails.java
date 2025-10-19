package heart_link.infrastructure.auth;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import heart_link.application.admin.repository.entity.AdminEntity;
import java.util.Collection;
import java.util.List;

public class AdminDetails implements UserDetails {

    private final AdminEntity adminEntity;

    public AdminDetails(AdminEntity adminEntity) {
        this.adminEntity = adminEntity;
    }

    public AdminEntity getAdmin() {
        return adminEntity;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + adminEntity.getRole().name()));
    }

    @Override
    public String getPassword() {
        return adminEntity.getPassword();
    }

    @Override
    public String getUsername() {
        return adminEntity.getEmail();
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
