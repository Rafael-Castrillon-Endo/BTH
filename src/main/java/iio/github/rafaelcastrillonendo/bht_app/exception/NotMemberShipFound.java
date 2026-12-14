package iio.github.rafaelcastrillonendo.bht_app.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class NotMemberShipFound extends RuntimeException {
    public NotMemberShipFound(String message) {
        super(message);
    }
}
