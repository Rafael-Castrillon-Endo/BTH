package iio.github.rafaelcastrillonendo.bht_app.message;

import iio.github.rafaelcastrillonendo.bht_app.conversationM.dto.MemberSummary;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.GetMessagesRequest;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.MessagePage;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.MessageSummary;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.SendMessageRequest;

import java.util.List;

public interface MessageService {

    MessageSummary sendMessage(Long userId, SendMessageRequest request);
    MessagePage getMessages(Long userId, GetMessagesRequest request);

}
