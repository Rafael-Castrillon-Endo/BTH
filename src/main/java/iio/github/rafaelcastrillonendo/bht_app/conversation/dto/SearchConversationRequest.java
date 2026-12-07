package iio.github.rafaelcastrillonendo.bht_app.conversation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SearchConversationRequest(
        @NotBlank
        @Size(min = 1, max = 50)
        String conversationName
) {
}
