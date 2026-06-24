package com.chitkara.bfhl.service;

import com.chitkara.bfhl.dto.BfhlRequestDto;
import com.chitkara.bfhl.dto.BfhlResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of BfhlService.
 * Contains all business logic for processing the input data array.
 */
@Service
public class BfhlServiceImpl implements BfhlService {

    @Value("${app.user.full-name}")
    private String fullName;

    @Value("${app.user.dob}")
    private String dob;

    @Value("${app.user.email}")
    private String email;

    @Value("${app.user.roll-number}")
    private String rollNumber;

    @Override
    public BfhlResponseDto processData(BfhlRequestDto request) {
        List<String> data = request.getData();

        List<String> evenNumbers = new ArrayList<>();
        List<String> oddNumbers = new ArrayList<>();
        List<String> alphabets = new ArrayList<>();
        List<String> specialCharacters = new ArrayList<>();
        long numericSum = 0;

        for (String item : data) {
            if (isNumeric(item)) {
                long num = Long.parseLong(item);
                numericSum += num;
                if (num % 2 == 0) {
                    evenNumbers.add(item);
                } else {
                    oddNumbers.add(item);
                }
            } else if (isAlphabet(item)) {
                // Convert each character to uppercase for the alphabets array
                alphabets.add(item.toUpperCase());
            } else {
                // Everything else is a special character / mixed token
                specialCharacters.add(item);
            }
        }

        // Build concat_string: collect all alphabet characters in order,
        // reverse them, then apply alternating caps (uppercase for index 0, 2, 4...
        // lowercase for index 1, 3, 5...)
        String concatString = buildConcatString(data);

        String userId = fullName.toLowerCase() + "_" + dob;

        return BfhlResponseDto.builder()
                .isSuccess(true)
                .userId(userId)
                .email(email)
                .rollNumber(rollNumber)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialCharacters)
                .sum(String.valueOf(numericSum))
                .concatString(concatString)
                .build();
    }

    /**
     * Checks if the given token is a valid integer (positive or negative).
     */
    private boolean isNumeric(String token) {
        if (token == null || token.isEmpty()) return false;
        try {
            Long.parseLong(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if every character in the token is an English letter (a-z / A-Z).
     * Handles multi-character tokens like "ABCD" or "DOE".
     */
    private boolean isAlphabet(String token) {
        if (token == null || token.isEmpty()) return false;
        for (char c : token.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Builds the concat_string:
     * 1. Walk through the original data in order.
     * 2. For each token that is purely alphabetic, append all its characters
     *    (in token order) to the working character list.
     * 3. Reverse the entire collected character list.
     * 4. Apply alternating caps: index 0 → uppercase, index 1 → lowercase, etc.
     *
     * Example A: data = ["a","1","334","4","R","$"]
     *   → alphabet chars in order: ['a','R']
     *   → reversed: ['R','a']
     *   → alternating caps: 'R'(upper),'a'(lower) → "Ra"
     *
     * Example C: data = ["A","ABCD","DOE"]
     *   → alphabet chars in order: ['A','A','B','C','D','D','O','E']
     *   → reversed: ['E','O','D','D','C','B','A','A']
     *   → alternating caps: E,o,D,d,C,b,A,a → "EoDdCbAa"
     */
    private String buildConcatString(List<String> data) {
        List<Character> chars = new ArrayList<>();

        for (String item : data) {
            if (isAlphabet(item)) {
                for (char c : item.toCharArray()) {
                    chars.add(c);
                }
            }
        }

        // Reverse the collected character list
        int left = 0, right = chars.size() - 1;
        while (left < right) {
            char tmp = chars.get(left);
            chars.set(left, chars.get(right));
            chars.set(right, tmp);
            left++;
            right--;
        }

        // Apply alternating caps: even index → uppercase, odd index → lowercase
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chars.size(); i++) {
            if (i % 2 == 0) {
                sb.append(Character.toUpperCase(chars.get(i)));
            } else {
                sb.append(Character.toLowerCase(chars.get(i)));
            }
        }

        return sb.toString();
    }
}
