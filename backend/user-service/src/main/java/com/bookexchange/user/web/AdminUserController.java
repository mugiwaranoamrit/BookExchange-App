package com.bookexchange.user.web;

import com.bookexchange.user.domain.UserProfile;
import com.bookexchange.user.dto.UserProfileResponse;
import com.bookexchange.user.repository.UserProfileRepository;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/users/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserProfileRepository repo;

    @GetMapping
    public Page<UserProfileResponse> list(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(size, 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserProfile> pg = (q == null || q.isBlank())
                ? repo.findAll(p)
                : repo.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(q.trim(), q.trim(), p);
        return pg.map(UserProfileResponse::from);
    }

    public record ToggleActive(Boolean active) {}

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserProfileResponse> setActive(@PathVariable("id") String id,
                                                         @RequestBody ToggleActive req) {
        if (req == null || req.active() == null) {
            return ResponseEntity.badRequest().build();
        }
        UserProfile u = repo.findById(id).orElseThrow();
        u.setActive(req.active());
        return ResponseEntity.ok(UserProfileResponse.from(repo.save(u)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") String id) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        repo.deleteById(id);
    }

    @PutMapping("/admin/{id}/deactivate")
    public ResponseEntity<UserProfileResponse> deactivateUser(@PathVariable String id) {
        UserProfile user = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        user.setActive(false);  // Deactivate user
        repo.save(user);  // Save updated user

        return ResponseEntity.ok(UserProfileResponse.from(user));  // Return updated response
    }

}
