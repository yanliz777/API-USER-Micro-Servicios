package com.jwt.yf.demojwt.services;

import com.jwt.yf.demojwt.dto.EventDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.jwt.yf.demojwt.dto.UserDto;
import com.jwt.yf.demojwt.dto.UserUpdateRequest;
import com.jwt.yf.demojwt.entities.User;
import com.jwt.yf.demojwt.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.util.Set;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class UserService {


    private final UserRepository userRepo;
    private final NotifierEventService notifierEventService;
    private final PasswordEncoder passwordEncoder;

    private static final Set<String> ALLOWED_SORTS =
            Set.of("id","username","firstname","lastname","country");


    private static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getFirstname(), u.getLastname(), u.getCountry(), u.getRole());
    }

    @Transactional(readOnly = true)
    public Page<User> search(String q, Pageable pageable) {
        return userRepo.search(q, pageable);
    }


    @Transactional(readOnly = true)
    public UserDto getById(Integer id) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No existe"));
        return toDto(u);
    }


    @Transactional
    public UserDto update(Integer id, UserUpdateRequest req) { // Cambié Long por Integer
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No existe"));
        u.setFirstname(req.firstname());
        u.setLastname(req.lastname());
        u.setCountry(req.country());
        if (req.newPassword() != null && !req.newPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.newPassword()));
        }
        userRepo.save(u);

        notifierEventService.sendTest(EventDTO.builder()
                .idNotification(4L)
                .channelNotification("Updated user")
                .emailUser(u.getUsername())
                .build().toString());

        return toDto(u);
    }

    @Transactional
    public UserDto patch(Integer id, UserUpdateRequest req) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No existe"));
        if (req.firstname() != null) u.setFirstname(req.firstname());
        if (req.lastname() != null) u.setLastname(req.lastname());
        if (req.country() != null) u.setCountry(req.country());
        if (req.newPassword() != null && !req.newPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.newPassword()));
        }
        userRepo.save(u);
        return toDto(u);
    }


    @Transactional
    public void delete(Integer id) {
        if (!userRepo.existsById(id)) {
            throw new ResponseStatusException(NOT_FOUND, "No existe");
        }
        userRepo.deleteById(id);
    }

    public Sort sanitizeSort(Sort sort) {
        return Sort.by(
                sort.stream()
                        .filter(o -> ALLOWED_SORTS.contains(o.getProperty()))
                        .toList()
        );
    }
}