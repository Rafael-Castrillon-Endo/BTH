package iio.github.rafaelcastrillonendo.bht_app.invitation;

import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.RespondInvitationRequest;

public interface InvitationService {

    void respondToInvitation(Long userId, RespondInvitationRequest request);

}
