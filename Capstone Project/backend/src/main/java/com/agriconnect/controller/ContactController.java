package com.agriconnect.controller;

import com.agriconnect.common.ApiResponse;
import com.agriconnect.entity.ContactMessage;
import com.agriconnect.repository.ContactMessageRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/contact")
@Tag(name = "Contact", description = "Public Contact Us inquiry submission")
public class ContactController {

    private final ContactMessageRepository contactMessageRepository;

    public ContactController(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    @PostMapping
    @Operation(summary = "Submit a contact message")
    public ResponseEntity<ApiResponse<Map<String, Object>>> submit(@Valid @RequestBody ContactRequest request) {
        ContactMessage msg = new ContactMessage();
        msg.setName(request.name().trim());
        msg.setEmail(request.email().trim().toLowerCase());
        msg.setPhone(request.phone());
        msg.setSubject(request.subject().trim());
        msg.setMessage(request.message().trim());
        msg = contactMessageRepository.save(msg);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Thank you! Your message has been received.",
                        Map.of("id", msg.getId(), "status", msg.getStatus().name())));
    }

    public record ContactRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email @Size(max = 160) String email,
            @Size(max = 20) String phone,
            @NotBlank @Size(max = 200) String subject,
            @NotBlank @Size(max = 3000) String message
    ) {}
}
