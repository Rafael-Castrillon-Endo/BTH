package iio.github.rafaelcastrillonendo.bht_app.conversation.dto;

import jakarta.validation.constraints.NotNull;

public record RemoveMemberRequest(
        @NotNull
        Long conversationId,
        @NotNull
        Long memberId
) {
}
