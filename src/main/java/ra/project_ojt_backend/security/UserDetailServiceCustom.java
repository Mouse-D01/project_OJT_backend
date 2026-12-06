package ra.project_ojt_backend.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project_ojt_backend.model.entity.Role;
import ra.project_ojt_backend.model.entity.User;
import ra.project_ojt_backend.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailServiceCustom implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                if (role != null && role.getRoleName() != null) {
                    String roleName = role.getRoleName().trim();
                    if (!roleName.isEmpty()) {
                        String authority = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
                        grantedAuthorities.add(new SimpleGrantedAuthority(authority));
                    }
                }
            }
        }

        return new UserDetailCustom(user, grantedAuthorities);
    }
}
