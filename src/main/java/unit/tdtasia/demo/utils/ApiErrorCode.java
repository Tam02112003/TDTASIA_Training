package unit.tdtasia.demo.utils;

import lombok.Getter;

@Getter
public enum ApiErrorCode {
    SUCCESS(200, "Success"),
    CREATED(201, "Created successfully"),
    UPDATED(200, "Updated successfully"),
    DELETED(200, "Deleted successfully"),

    BAD_REQUEST(400, "Bad request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Resource not found"),
    CONFLICT(409, "Conflict error"),
    INTERNAL_ERROR(500, "Internal server error");

    private final int code;
    private final String defaultMessage;

    ApiErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }
}
