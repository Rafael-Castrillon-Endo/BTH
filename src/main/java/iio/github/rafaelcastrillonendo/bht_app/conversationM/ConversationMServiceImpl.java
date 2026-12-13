package iio.github.rafaelcastrillonendo.bht_app.conversationM;

import iio.github.rafaelcastrillonendo.bht_app.conversation.ConversationRepository;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.dto.GetMembersRequest;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.dto.MemberSummary;
import iio.github.rafaelcastrillonendo.bht_app.exception.BadRequestException;
import iio.github.rafaelcastrillonendo.bht_app.exception.NotFoundException;
import iio.github.rafaelcastrillonendo.bht_app.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConversationMServiceImpl implements ConversationMService{
    private final ConversationMemberRepository conversationMemberRepository;
    private final UserRepository userRepository;
    private final ConversationRepository conversationRepository;

    public ConversationMServiceImpl(ConversationMemberRepository conversationMemberRepository, UserRepository userRepository,
                                    ConversationRepository conversationRepository) {
        this.conversationMemberRepository = conversationMemberRepository;
        this.userRepository = userRepository;
        this.conversationRepository = conversationRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<MemberSummary> getMembers(Long userId, GetMembersRequest request) {
        if(!userRepository.existsById(userId)){
            throw new NotFoundException("User " + userId + " not found");
        }
        Long conversationId = request.conversationId();
        if(!conversationRepository.existsById(conversationId)){
            throw new NotFoundException("Conversation "+ conversationId + " not found");
        }
        /*
            UserRepository and conversationRepository both queries could be replaced with
            conversationMemberRepo... but better response messages are worth it
         */
        if(!conversationMemberRepository.existsByConversationIdAndUserId(conversationId, userId)){
            throw new NotFoundException("User " + userId + " doesn't belong to this conversation");
        }
        return conversationMemberRepository.membersOfAConversation(conversationId);
    }

}
