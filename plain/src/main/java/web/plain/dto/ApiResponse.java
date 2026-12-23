package web.plain.dto;

import java.util.Map;

/** The one JSON shape every endpoint answers with. "errors" maps a field name to its message. */
public record ApiResponse(boolean success, String message, String referenceNumber, Map<String, String> errors) {

    public static ApiResponse ok(String referenceNumber, String message) {
        return new ApiResponse(true, message, referenceNumber, Map.of());
    }

    public static ApiResponse error(String message) {
        return new ApiResponse(false, message, null, Map.of());
    }

    public static ApiResponse error(String message, Map<String, String> errors) {
        return new ApiResponse(false, message, null, errors);
    }
}
