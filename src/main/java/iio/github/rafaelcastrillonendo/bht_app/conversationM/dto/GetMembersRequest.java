package iio.github.rafaelcastrillonendo.bht_app.conversationM.dto;

import jakarta.validation.constraints.NotNull;

public record GetMembersRequest(
        @NotNull
        Long conversationId
) {
}
