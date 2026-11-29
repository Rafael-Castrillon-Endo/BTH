package iio.github.rafaelcastrillonendo.bht_app.message.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GetMessagesRequest(
        @NotNull
        Long conversationId,
        @Min(value = 0)
        Long cursor
) {
}
