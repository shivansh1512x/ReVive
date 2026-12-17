package com.revive.dto;

import jakarta.validation.constraints.Size;

public record RequestCreateRequest(@Size(max = 500) String message) {}
