package iio.github.rafaelcastrillonendo.bht_app.conversationM;

import iio.github.rafaelcastrillonendo.bht_app.conversationM.dto.GetMembersRequest;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.dto.MemberSummary;

import java.util.List;

public interface ConversationMService {

    List<MemberSummary> getMembers(Long userId, GetMembersRequest request);

}
