package unit.tdtasia.demo.dto.reponse;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;


@Getter
@Setter
public class ErrorResponse {
    private Instant timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private String errorId;

    public ErrorResponse() {

    }

    public ErrorResponse(Instant timestamp, int status, String error, String message, String path, String errorId) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.errorId = errorId;
    }

}

