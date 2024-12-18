package es.gossan.kernel.core.exceptions.http;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "Not found")
public class NotFoundRequestException extends RuntimeException {

    private static final long serialVersionUID = 4877856015239078678L;

    public NotFoundRequestException() {
        // No hacemos nada
    }
}
