package iio.github.rafaelcastrillonendo.bht_app.message;

import iio.github.rafaelcastrillonendo.bht_app.conversation.Conversation;
import iio.github.rafaelcastrillonendo.bht_app.conversation.ConversationRepository;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMemberRepository;
import iio.github.rafaelcastrillonendo.bht_app.exception.NotFoundException;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.MessageSummary;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.SendMessageRequest;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import iio.github.rafaelcastrillonendo.bht_app.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageServiceImpl implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ConversationMemberRepository  conversationMemberRepository;
    private final ConversationRepository conversationRepository;

    public MessageServiceImpl(MessageRepository messageRepository,  UserRepository userRepository,
                              ConversationMemberRepository conversationMemberRepository,
                              ConversationRepository conversationRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.conversationMemberRepository = conversationMemberRepository;
        this.conversationRepository = conversationRepository;
    }

    @Transactional
    @Override
    public MessageSummary sendMessage(Long userId, SendMessageRequest request) {
        User sender = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        if(!conversationMemberRepository.existsByConversationIdAndUserId(request.conversationId(), userId)){
            throw new NotFoundException("User " +  userId +" doesn't belong to the conversation or the conversation doesn't exist");
        }
        Conversation conversation = conversationRepository.findByIdForUpdate(request.conversationId())
                .orElseThrow(() -> new NotFoundException("Conversation " + request.conversationId() + " not found"));
        Message message = messageRepository.save(new Message(
                conversation,
                sender,
                request.message()
        ));
        conversationRepository.updateLastMessage(conversation.getId(), message);
        return new MessageSummary(
                userId,
                message.getId(),
                sender.getUsername(),
                message.getSentAt(),
                request.message()
        );
    }
}
