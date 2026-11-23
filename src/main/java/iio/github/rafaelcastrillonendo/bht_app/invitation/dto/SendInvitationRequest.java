package iio.github.rafaelcastrillonendo.bht_app.invitation.dto;

import jakarta.validation.constraints.NotNull;

public record SendInvitationRequest(
        @NotNull
        Long conversationId,
        @NotNull
        Long invitedId
){
}
