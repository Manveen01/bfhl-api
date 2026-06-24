package com.chitkara.bfhl.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for the /bfhl endpoint.
 * Accepts a list of strings (numbers, alphabets, special characters).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BfhlRequestDto {

    @NotNull(message = "data field must not be null")
    @JsonProperty("data")
    private List<String> data;
}
