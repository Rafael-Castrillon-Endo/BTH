package iio.github.rafaelcastrillonendo.bht_app.message;

import iio.github.rafaelcastrillonendo.bht_app.conversation.Conversation;
import iio.github.rafaelcastrillonendo.bht_app.conversation.ConversationRepository;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMemberRepository;
import iio.github.rafaelcastrillonendo.bht_app.exception.NotFoundException;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.GetMessagesRequest;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.MessagePage;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.MessageSummary;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.SendMessageRequest;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import iio.github.rafaelcastrillonendo.bht_app.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ConversationMemberRepository  conversationMemberRepository;
    private final ConversationRepository conversationRepository;

    private final long PAGE_SIZE = 100;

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

    @Transactional
    @Override
    public MessagePage getMessages(Long userId, GetMessagesRequest request) {
        if(!userRepository.existsById(userId)){
            throw new NotFoundException("User " + userId + " not found");
        }
        Long conversationId = request.conversationId();
        if(!conversationRepository.existsById(conversationId)){
            throw new NotFoundException("Conversation " + conversationId + " not found");
        }
        if(!conversationMemberRepository.existsByConversationIdAndUserId(conversationId, userId)){
            throw new NotFoundException("User " + userId + " doesn't belong to the conversation " + conversationId);
        }
        Long cursor = request.cursor();
        List<MessageSummary> messages;
        boolean hasNext = false;
        Long newCursor = null;
        if(cursor == null){ // Requester is requesting for the newest messages
            messages = messageRepository.fetchNewerMessages(conversationId, PAGE_SIZE + 1);
        }else{
            messages = messageRepository.fetchOlderMessages(cursor, conversationId, PAGE_SIZE + 1);
        }
        if(!messages.isEmpty() &&  messages.size() > PAGE_SIZE){
            hasNext = true;
            messages.removeLast();
            newCursor = messages.getLast().messageId();
        }
        return new MessagePage(
                messages,
                hasNext,
                newCursor
        );
    }

}
