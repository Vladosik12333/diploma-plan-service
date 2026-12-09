package by.vb.diplomaplanservice.dto;

import lombok.Builder;

@Builder
public record BasicResponse<T>(T data, String message, boolean success) {
}