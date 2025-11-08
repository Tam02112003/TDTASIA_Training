package unit.tdtasia.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import unit.tdtasia.demo.entity.Role;
import unit.tdtasia.demo.entity.User;
import unit.tdtasia.demo.repository.UserRepository;
import unit.tdtasia.demo.repository.RoleRepository;
import unit.tdtasia.demo.utils.auth.PasswordUtils;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.HashSet;


@Service
@Slf4j
public class UserServices {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserServices(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    // Register
    @Transactional
    public User register(String username, String email, String password, Set<String> roleNames) {
        if (userRepository.existsByUsername(username)) {
            log.warn("Username already exists: username={}", username);
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            log.warn("Email already exists: email={}", email);
            throw new RuntimeException("Email already exists");
        }

        // Ensure roles are managed/persisted entities to avoid TransientObjectException
        Set<Role> managedRoles = new HashSet<>();
        if (roleNames != null) {
            managedRoles = roleNames.stream()
                    .filter(name -> name != null && !name.isBlank())
                    .map(name -> {
                        Role existing = roleRepository.findByName(name);
                        if (existing != null) return existing;

                        // create and save new role, handle concurrent insert race
                        Role toSave = Role.builder().name(name).build();
                        try {
                            return roleRepository.save(toSave);
                        } catch (DataIntegrityViolationException dive) {
                            // another transaction inserted the same role concurrently; fetch it
                            Role retry = roleRepository.findByName(name);
                            if (retry != null) return retry;
                            // if still null, rethrow
                            throw dive;
                        }
                    })
                    .collect(Collectors.toSet());
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(PasswordUtils.hashPassword(password))
                .roles(managedRoles)
                .build();

        return userRepository.save(user);
    }


}
