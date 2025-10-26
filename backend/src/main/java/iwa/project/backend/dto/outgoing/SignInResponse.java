package iwa.project.backend.dto.outgoing;

import iwa.project.backend.models.User;

public record SignInResponse(String token, String type, String email, String role) {
    public static SignInResponse fromUser(String token, String email, String role) {
        return new SignInResponse(
                token, "Bearer", email, role
        );
    }
}
