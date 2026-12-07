package iio.github.rafaelcastrillonendo.bht_app.conversation.dto;

import jakarta.validation.constraints.NotNull;

public record LeaveConversationRequest(
        @NotNull
        Long conversationId
) {
}
