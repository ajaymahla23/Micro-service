package com.microserviceproject.user.service.dto;

import java.util.Date;

public record AuthResponse(String token, Date createdAt,Date expire) {

}
