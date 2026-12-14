package iio.github.rafaelcastrillonendo.bht_app.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class UnsuccessfulUpdate extends RuntimeException {
    public UnsuccessfulUpdate(String message) {
        super(message);
    }
}
