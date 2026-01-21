package grant.umnik.soap.service.models;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Set;
import java.util.stream.Collectors;

public enum Role {
    ADMIN(Set.of(Permission.VIDEO_UPLOAD, Permission.VIDEO_DOWNLOAD, Permission.REPORT_GENERATE, Permission.USER_CRUD, Permission.DIRECTOR_CRUD, Permission.ORGANIZATION_CRUD)),
    DIRECTOR(Set.of(Permission.VIDEO_UPLOAD, Permission.VIDEO_DOWNLOAD, Permission.REPORT_GENERATE, Permission.USER_CRUD)),
    EMPLOYEE(Set.of(Permission.VIDEO_UPLOAD, Permission.VIDEO_DOWNLOAD, Permission.REPORT_GENERATE)),
    PHYSICAL_PERSON(Set.of(Permission.VIDEO_UPLOAD, Permission.VIDEO_DOWNLOAD, Permission.REPORT_GENERATE));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    //Реализация меппера для перевода пермишена в SimpleGrantedAuthority, который необходим для SpringSecurity
    //GrantedAuthority будет использовать данный SimpleGrantedAuthority для хранения коллекции прав пользователя
    public Set<SimpleGrantedAuthority> getAuthority() {
        Set<SimpleGrantedAuthority> authorities = permissions.stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(Collectors.toSet());

        authorities.add(new SimpleGrantedAuthority("ROLE_" + name()));
        return authorities;
    }
}
