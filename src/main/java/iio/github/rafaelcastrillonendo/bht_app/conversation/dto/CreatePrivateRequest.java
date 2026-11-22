package iio.github.rafaelcastrillonendo.bht_app.conversation.dto;

import jakarta.validation.constraints.NotNull;

public record CreatePrivateRequest(
        @NotNull
        Long secondUserId
) {
}
