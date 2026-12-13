package iio.github.rafaelcastrillonendo.bht_app.invitation;

import iio.github.rafaelcastrillonendo.bht_app.conversation.Conversation;
import iio.github.rafaelcastrillonendo.bht_app.conversation.ConversationRepository;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMember;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMemberRepository;
import iio.github.rafaelcastrillonendo.bht_app.enums.InvitationStatus;
import iio.github.rafaelcastrillonendo.bht_app.exception.BadRequestException;
import iio.github.rafaelcastrillonendo.bht_app.exception.NotFoundException;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.CancelInvitationRequest;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.InvitationSummary;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.RespondInvitationRequest;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.SendInvitationRequest;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import iio.github.rafaelcastrillonendo.bht_app.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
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
        Conversation conversation = conversationRepository.findByIdForUpdate(conversationId)
                .orElseThrow(() -> new NotFoundException("Conversation with id " + conversationId + " not found"));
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

    @Transactional
    @Override
    public InvitationSummary sendInvitation(Long userId, SendInvitationRequest request) {
        if(Objects.equals(userId, request.invitedId())){
            throw new BadRequestException("You cannot send an invitation to yourself");
        }
        User inviter = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        Long invitedId = request.invitedId();
        if(!userRepository.existsById(invitedId)){
            throw new NotFoundException("User " + invitedId + " not found");
        }
        Conversation conversation = conversationRepository.findById(request.conversationId())
                .orElseThrow(() -> new NotFoundException("Conversation " + request.conversationId() + " not found"));
        if(!conversation.isGroup()){
            throw new BadRequestException("You cannot invite someone to a private conversation");
        }
        if(!conversationMemberRepository.existsByConversationIdAndUserId(conversation.getId(), inviter.getId())){
            throw new BadRequestException("The requester doesn't belong to the group");
        }
        if(conversationMemberRepository.existsByConversationIdAndUserId(conversation.getId(), invitedId)){
            throw new BadRequestException("The invited user already belong to the group");
        }
        if(invitationRepository.existsByConversationIdAndInvitedUserIdAndStatus(
                conversation.getId(), invitedId, InvitationStatus.PENDING)){
            throw new BadRequestException("Invitation is already pending to this group");
        }
        //default status = PENDING
        Invitation newInvitation = invitationRepository.save(new Invitation(
                conversation, inviter, userRepository.getReferenceById(invitedId)
        ));
        return new InvitationSummary(
                newInvitation.getId(),
                conversation.getId(),
                conversation.getName(),
                inviter.getUsername(),
                newInvitation.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    @Override
    public List<InvitationSummary> getPendingInvitations(Long userId) {
        if(!userRepository.existsById(userId)){
            throw new NotFoundException("User " + userId + " not found");
        }
        return invitationRepository.findReceivedByStatus(
                userId,
                InvitationStatus.PENDING
        );
    }

    @Transactional
    @Override
    public void cancelInvitation(Long userId, CancelInvitationRequest request) {
        if(!userRepository.existsById(userId)){
            throw new NotFoundException("User " + userId + " not found");
        }
        Long invitationId = request.invitationId();
        if(!invitationRepository.existsById(invitationId)){
            throw new NotFoundException("Invitation " + invitationId + " not found");
        }
        int res = invitationRepository.cancelAnInvitation(userId, invitationId);
        if(res == 0){
            throw new NotFoundException("There is no invitation to cancel");
        }
    }

}
