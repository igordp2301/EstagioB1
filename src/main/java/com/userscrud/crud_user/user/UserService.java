package com.userscrud.crud_user.user;

import com.userscrud.crud_user.web.BusinessException;
import com.userscrud.crud_user.web.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario com id " + id + " nao encontrado."));
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario com e-mail " + email + " nao encontrado."));
    }

    @Transactional
    public User create(CreateUserRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        validateEmailAvailability(normalizedEmail, null);

        User user = User.builder()
                .name(request.name().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password().trim()))
                .role(request.role())
                .campus(normalizeCampus(request.campus()))
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public User update(Long id, UpdateUserRequest request) {
        User existingUser = findById(id);
        String normalizedEmail = normalizeEmail(request.email());
        validateEmailAvailability(normalizedEmail, id);

        existingUser.setName(request.name().trim());
        existingUser.setEmail(normalizedEmail);
        existingUser.setRole(request.role());
        existingUser.setCampus(normalizeCampus(request.campus()));

        if (StringUtils.hasText(request.password())) {
            existingUser.setPassword(passwordEncoder.encode(request.password().trim()));
        }

        return userRepository.save(existingUser);
    }

    @Transactional
    public void delete(Long id) {
        User user = findById(id);
        userRepository.delete(user);
    }

    private void validateEmailAvailability(String email, Long currentUserId) {
        userRepository.findByEmailIgnoreCase(email)
                .filter(user -> !user.getId().equals(currentUserId))
                .ifPresent(user -> {
                    throw new BusinessException("Ja existe um usuario cadastrado com este e-mail.");
                });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizeCampus(String campus) {
        if (!StringUtils.hasText(campus)) {
            return null;
        }
        return campus.trim();
    }
}
