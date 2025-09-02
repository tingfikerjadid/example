package com.fikerjadid.example.exception_handling.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    @JsonProperty("__type")
    private String type;

    /**
     * A human-readable message providing more details about the error.
     */
    private String message;

    /**
     * A key that can be used to look up a localized message for the error.
     */
    private String messageKey;

    /**
     * An array of arguments that can be used to format the localized message.
     */
    private Object[] messageArgs;

    /**
     * The timestamp when the error occurred.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    private LocalDateTime timestamp;


    /**
     * The API request path that resulted in the error.
     */
    private String requestPath;

    /**
     * The HTTP status code associated with the error.
     */
    private Integer httpStatus;

    /**
     * A specific error code that identifies the type of error.
     */
    private String errorCode;

    private List<ValidationError> validationErrors;

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ValidationError {

        private String field;
        private String code;
        private String message;
        private String messageKey;
        private Object[] messageArgs;
        private Object rejectedValue;
        private Map<String, Object> context;
    }
}