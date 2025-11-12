package com.jwt.yf.demojwt.dto;

import lombok.Builder;

@Builder
public record EventDTO(
        Long idNotification,
        String emailUser,
        String channelNotification
) {
}
