package iio.github.rafaelcastrillonendo.bht_app.invitation;

import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.InvitationSummary;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.RespondInvitationRequest;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.SendInvitationRequest;

public interface InvitationService {

    void respondToInvitation(Long userId, RespondInvitationRequest request);
    InvitationSummary sendInvitation(Long userId, SendInvitationRequest request);

}
