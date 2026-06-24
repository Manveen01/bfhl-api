package com.chitkara.bfhl.service;

import com.chitkara.bfhl.dto.BfhlRequestDto;
import com.chitkara.bfhl.dto.BfhlResponseDto;

/**
 * Service interface for BFHL business logic.
 * Defines the contract for processing input data arrays.
 */
public interface BfhlService {

    /**
     * Processes the input data array and returns a structured response
     * containing separated numbers, alphabets, special characters,
     * their sum, and a concatenated alternating-caps string.
     *
     * @param request the request DTO containing the data array
     * @return a fully populated BfhlResponseDto
     */
    BfhlResponseDto processData(BfhlRequestDto request);
}
