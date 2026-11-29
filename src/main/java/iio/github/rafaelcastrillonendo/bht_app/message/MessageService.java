package iio.github.rafaelcastrillonendo.bht_app.message;

import iio.github.rafaelcastrillonendo.bht_app.message.dto.MessageSummary;
import iio.github.rafaelcastrillonendo.bht_app.message.dto.SendMessageRequest;

public interface MessageService {

    MessageSummary sendMessage(Long userId, SendMessageRequest request);


}
