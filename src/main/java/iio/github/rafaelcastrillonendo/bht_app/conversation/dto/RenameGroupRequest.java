package iio.github.rafaelcastrillonendo.bht_app.conversation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RenameGroupRequest(
        @NotNull
        Long conversationId,
        @NotBlank
        @Size(min=3, max=50)
        String newName
) {
}
