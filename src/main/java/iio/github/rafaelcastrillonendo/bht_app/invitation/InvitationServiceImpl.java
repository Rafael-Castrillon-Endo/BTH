package iio.github.rafaelcastrillonendo.bht_app.invitation;

import iio.github.rafaelcastrillonendo.bht_app.conversation.ConversationRepository;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMember;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMemberRepository;
import iio.github.rafaelcastrillonendo.bht_app.enums.InvitationStatus;
import iio.github.rafaelcastrillonendo.bht_app.exception.BadRequestException;
import iio.github.rafaelcastrillonendo.bht_app.exception.NotFoundException;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.RespondInvitationRequest;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import iio.github.rafaelcastrillonendo.bht_app.user.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class InvitationServiceImpl implements InvitationService {
    private final InvitationRepository invitationRepository;
    private final ConversationRepository conversationRepository;
    private final ConversationMemberRepository conversationMemberRepository;
    private final UserRepository userRepository;

    public InvitationServiceImpl(InvitationRepository invitationRepository,  ConversationRepository conversationRepository,
                                 ConversationMemberRepository conversationMemberRepository, UserRepository userRepository) {
        this.invitationRepository = invitationRepository;
        this.conversationRepository = conversationRepository;
        this.conversationMemberRepository = conversationMemberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    @Override
    public void respondToInvitation(Long userId, RespondInvitationRequest request) {
        InvitationStatus status = request.status();
        if(status.equals(InvitationStatus.PENDING)){
            throw new BadRequestException("Respond with PENDING status isn't allowed");
        }
        Long conversationId = request.conversationId();
        Long invitationId = request.invitationId();
        if(!invitationRepository.existsByIdAndConversationIdAndInvitedUserId(invitationId, conversationId, userId)){
            throw new NotFoundException("Invitation not found");
        }
        int res = invitationRepository.respond(invitationId, userId, status);
        if(res == 0){
            throw new BadRequestException("It was not possible to respond the invitation");
        }
        if(status.equals(InvitationStatus.ACCEPTED) &&
                !conversationMemberRepository.existsByConversationIdAndUserId(conversationId, userId)){
            conversationMemberRepository.save(new ConversationMember(
                    conversationRepository.getReferenceById(conversationId),
                    userRepository.getReferenceById(userId)
            ));
        }
    }

}
