package iio.github.rafaelcastrillonendo.bht_app.conversation;

import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.*;

import java.util.List;

public interface ConversationService {

    ConversationDefSummary createGroup(Long currentUserId, CreateGroupRequest  createGroupRequest);
    ConversationDefSummary getOrCreatePrivateGroup(Long currentUserId, CreatePrivateRequest createPrivateRequest);
    void leaveConversation(Long currentUserId, LeaveConversationRequest request);
    void removeMember(Long currentUserId, RemoveMemberRequest request);
    List<ConversationSummary> getConversations(Long currentUserId);
    List<ConversationSummary> searchConversations(Long currentUserId, SearchConversationRequest request);
    void renameGroup(Long userId, RenameGroupRequest request);


}
