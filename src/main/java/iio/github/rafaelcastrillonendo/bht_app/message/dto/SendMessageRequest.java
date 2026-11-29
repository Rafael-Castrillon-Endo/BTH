package iio.github.rafaelcastrillonendo.bht_app.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank
        @NotNull
        @Size(max = 4000)
        String message,
        @NotNull
        Long conversationId
) {
}
