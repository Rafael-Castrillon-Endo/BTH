package iio.github.rafaelcastrillonendo.bht_app.conversation;

import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.*;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMember;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMemberRepository;
import iio.github.rafaelcastrillonendo.bht_app.exception.*;
import iio.github.rafaelcastrillonendo.bht_app.invitation.Invitation;
import iio.github.rafaelcastrillonendo.bht_app.invitation.InvitationRepository;
import iio.github.rafaelcastrillonendo.bht_app.message.MessageRepository;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import iio.github.rafaelcastrillonendo.bht_app.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.Instant;
import java.util.*;
import java.util.stream.Stream;


@Service
public class ConversationServiceImpl implements ConversationService{
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final InvitationRepository invitationRepository;
    private final ConversationMemberRepository conversationMemberRepository;
    private final MessageRepository messageRepository;

    public ConversationServiceImpl(ConversationRepository conversationRepository,  UserRepository userRepository,
                                   InvitationRepository invitationRepository,  ConversationMemberRepository conversationMemberRepository,
                                   MessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
        this.invitationRepository = invitationRepository;
        this.conversationMemberRepository = conversationMemberRepository;
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional
    public ConversationDefSummary createGroup(Long currentUserId, CreateGroupRequest createGroupRequest) {
        User currentUser = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new NotFoundException("User " +  currentUserId + " not found"));
        Set<Long> membersId = new HashSet<>(createGroupRequest.memberIds());
        membersId.remove(currentUser.getId()); // It is not necessary that membersId contains currentUser id
        if(membersId.isEmpty()){
            throw new BadRequestException("There must be at least one other member");
        }
        long countMembers = userRepository.countByIdIn(membersId);
        if(membersId.size() != countMembers){ // count members could never be greater than memberIds.size()
            throw new BadRequestException(membersId.size() - countMembers + " members not found");
        }
        Conversation newConversation = conversationRepository.save(new Conversation(
                createGroupRequest.name(),
                true,
                currentUser
        ));
        // currentUser will always be the first admin
        conversationMemberRepository.save(new ConversationMember(newConversation, currentUser));
        List<Invitation> invitations = membersId.stream()
                //Default invitation status = PENDING
                .map(idUser -> new Invitation(
                        newConversation,
                        currentUser,
                        userRepository.getReferenceById(idUser)
                ))
                .toList();
        invitationRepository.saveAll(invitations);
        return new ConversationDefSummary(
                newConversation.getId(),
                true,
                newConversation.getName()
        );
    }

    @Override
    @Transactional
    public ConversationDefSummary getOrCreatePrivateGroup(Long currentUserId, CreatePrivateRequest createPrivateRequest) {
        if(Objects.equals(currentUserId, createPrivateRequest.secondUserId())){
            throw new BadRequestException("You cannot create a private group with yourself");
        }
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException("User " +  currentUserId + " not found"));
        User secondUser = userRepository.findById(createPrivateRequest.secondUserId())
                .orElseThrow(() -> new NotFoundException("User " +  createPrivateRequest.secondUserId() + " not found"));
        Long lowId = Math.min(currentUserId, createPrivateRequest.secondUserId());
        Long  highId = Math.max(currentUserId, createPrivateRequest.secondUserId());
        return conversationRepository.findByUserLowIdAndUserHighId(lowId, highId)
                .map(c -> new ConversationDefSummary(
                        c.getId(), c.isGroup(), secondUser.getUsername()
                ))
                .orElseGet(() -> {
                    Conversation newConversation = conversationRepository.save(new Conversation(
                            null,
                            false,
                            lowId,
                            highId
                    ));
                    conversationMemberRepository.save(new ConversationMember(newConversation, currentUser));
                    conversationMemberRepository.save(new ConversationMember(newConversation, secondUser));
                    return new ConversationDefSummary(
                            newConversation.getId(),
                            false,
                            secondUser.getUsername()
                    );
                });
    }

    @Transactional
    @Override
    public void leaveConversation(Long currentUserId, LeaveConversationRequest request) {
        Long conversationId = request.conversationId();
        if(!userRepository.existsById(currentUserId)){
            throw new NotFoundException("User " +  currentUserId + " not found");
        }
        Conversation conversation = conversationRepository.findByIdForUpdate(conversationId)
                .orElseThrow(() -> new  NotFoundException("Conversation " +  conversationId + " not found"));
        if(!conversationMemberRepository.existsByConversationIdAndUserId(conversationId, currentUserId)){
            throw new BadRequestException("User " +  currentUserId + " doesn't belong to this conversation");
        }
        if(!conversation.isGroup()){
            throw new BadRequestException("You cannot leave a private conversation");
        }
        Long adminId = conversation.getAdmin().getId();
        long remainingMembers = conversationMemberRepository.countByConversationId(conversation.getId()) - 1;
        if(remainingMembers > 0){
            if(adminId.equals(currentUserId)) {
                Long otherUserId = conversationMemberRepository.findOldestNonAdminMemberId(conversationId)
                        //this shouldn't happen since remainingMembers > 0
                        .orElseThrow(() -> new RuntimeException("There is no other user to become an admin"));
                User newAdmin = userRepository.getReferenceById(otherUserId);
                conversationRepository.updateAdmin(conversationId, newAdmin);
            }
            conversationMemberRepository.leaveConversation(conversationId, currentUserId);
        }else{
            //This is the last user who belongs to this conversation so the conversation must be deleted
            conversationRepository.updateLastMessage(conversationId, null);
            conversationMemberRepository.leaveConversation(conversationId, currentUserId);
            messageRepository.deleteMessagesByConversationId(conversationId);
            invitationRepository.deleteAllByConversationId(conversationId);
            conversationRepository.deleteConversationById(conversationId);
        }
    }

    @Transactional
    @Override
    public void removeMember(Long currentUserId, RemoveMemberRequest request) {
        Conversation conversation = conversationRepository.findByIdForUpdate(request.conversationId())
                .orElseThrow(() -> new NotFoundException("Conversation " +  request.conversationId() + " not found"));
        if(currentUserId.equals(request.memberId())){
            throw new BadRequestException("You cannot remove yourself");
        }
        if(!conversation.isGroup()){
            throw new BadRequestException("You cannot remove a person from a private conversation");
        }
        Long memberId = request.memberId();
        if(!userRepository.existsById(memberId)){
            throw new NotFoundException("User " +  memberId + " not found");
        }
        Long adminId = conversation.getAdmin().getId();
        if(!adminId.equals(currentUserId)){
            //current user couldn't even belong to the conversation
            throw new NotAdminException("User " + currentUserId + " is not admin of the group");
        }
        if(!conversationMemberRepository.existsByConversationIdAndUserId(conversation.getId(), memberId)){
            throw new BadRequestException("User " +  memberId + " is not member");
        }
        conversationMemberRepository.deleteMembership(conversation.getId(), memberId, adminId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ConversationSummary> getConversations(Long currentUserId) {
        if(!userRepository.existsById(currentUserId)){
            throw new NotFoundException("User " +  currentUserId + " not found");
        }
        return conversationRepository.findAllByUserId(currentUserId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<ConversationSummary> searchConversations(Long currentUserId, SearchConversationRequest request) {
        if(!userRepository.existsById(currentUserId)){
            throw new NotFoundException("User " +  currentUserId + " not found");
        }
        String conversationName = request.conversationName();
        return Stream.concat(conversationRepository.findConversationsByName(conversationName, currentUserId).stream(),
                conversationRepository.findPrivateConversationsByName(conversationName, currentUserId).stream())
                .sorted(Comparator.comparing(ConversationSummary::lastMessageAt, Comparator.<Instant>nullsLast(Comparator.reverseOrder())))
                .toList();
    }



    @Transactional
    @Override
    public void renameGroup(Long userId, RenameGroupRequest request) {
        if(!conversationMemberRepository.existsByConversationIdAndUserId(request.conversationId(), userId)){
            throw new NotMemberShipFound("You aren't allowed to rename this group");
        }
        Conversation conversation = conversationRepository.findByIdForUpdate(request.conversationId())
                .orElseThrow(() -> new NotFoundException("Conversation " +  request.conversationId() + " not found"));
        if(!conversation.isGroup()){
            throw new BadRequestException("You cannot rename a private group");
        }
        Long adminId = conversation.getAdmin().getId();
        if(!userId.equals(adminId)){
            throw new NotAdminException("You aren't allowed to rename this group");
        }
        int res = conversationRepository.updateGroupName(adminId, conversation.getId(), request.newName());
        if(res == 0){
            throw new UnsuccessfulUpdate("We didn't manage to update this group. Please, try it later.");
        }
    }

}
