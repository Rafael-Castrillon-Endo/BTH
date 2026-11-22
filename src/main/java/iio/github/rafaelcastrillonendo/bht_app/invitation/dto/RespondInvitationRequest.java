package iio.github.rafaelcastrillonendo.bht_app.invitation.dto;

import iio.github.rafaelcastrillonendo.bht_app.enums.InvitationStatus;
import jakarta.validation.constraints.NotNull;

public record RespondInvitationRequest(
        @NotNull
        Long invitationId,
        @NotNull
        Long conversationId,
        @NotNull
        InvitationStatus status
) {
}
