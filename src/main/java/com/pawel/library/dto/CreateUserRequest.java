package com.pawel.library.dto;
import jakarta.validation.constraints.AssertTrue;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.nio.charset.StandardCharsets;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(

        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Size(min = 12, max = 72)
        String password

)
{
        @AssertTrue(message = "Password must not exceed 72 bytes")
        @JsonIgnore
        public boolean isPasswordLengthValid() {
                return password == null ||
                        password.getBytes(StandardCharsets.UTF_8).length <= 72;
        }

}