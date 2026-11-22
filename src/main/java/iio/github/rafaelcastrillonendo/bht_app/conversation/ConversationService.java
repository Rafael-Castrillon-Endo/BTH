package iio.github.rafaelcastrillonendo.bht_app.conversation;

import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.ConversationDefSummary;
import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.ConversationSummary;
import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.CreateGroupRequest;
import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.CreatePrivateRequest;

public interface ConversationService {

    ConversationDefSummary createGroup(Long currentUserId, CreateGroupRequest  createGroupRequest);
    ConversationDefSummary createPrivateGroup(Long currentUserId, CreatePrivateRequest createPrivateRequest);

}
