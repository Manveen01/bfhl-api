package com.chitkara.bfhl;

import com.chitkara.bfhl.dto.BfhlRequestDto;
import com.chitkara.bfhl.dto.BfhlResponseDto;
import com.chitkara.bfhl.service.BfhlServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BfhlServiceImpl covering all three example cases
 * from the problem statement plus edge cases.
 */
class BfhlServiceImplTest {

    private BfhlServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BfhlServiceImpl();
        // Inject @Value fields manually for unit testing
        ReflectionTestUtils.setField(service, "fullName", "john_doe");
        ReflectionTestUtils.setField(service, "dob", "17091999");
        ReflectionTestUtils.setField(service, "email", "john@xyz.com");
        ReflectionTestUtils.setField(service, "rollNumber", "ABCD123");
    }

    // ─── Example A ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Example A: mixed data – numbers, letters, special chars")
    void testExampleA() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("a", "1", "334", "4", "R", "$"));
        BfhlResponseDto res = service.processData(req);

        assertTrue(res.isSuccess());
        assertEquals("john_doe_17091999", res.getUserId());
        assertEquals("john@xyz.com", res.getEmail());
        assertEquals("ABCD123", res.getRollNumber());

        assertEquals(List.of("1"), res.getOddNumbers());
        assertEquals(List.of("334", "4"), res.getEvenNumbers());
        assertEquals(List.of("A", "R"), res.getAlphabets());
        assertEquals(List.of("$"), res.getSpecialCharacters());
        assertEquals("339", res.getSum());
        assertEquals("Ra", res.getConcatString());
    }

    // ─── Example B ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Example B: multiple numbers, letters, and special chars")
    void testExampleB() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("2", "a", "y", "4", "&", "-", "*", "5", "92", "b"));
        BfhlResponseDto res = service.processData(req);

        assertTrue(res.isSuccess());
        assertEquals(List.of("5"), res.getOddNumbers());
        assertEquals(List.of("2", "4", "92"), res.getEvenNumbers());
        assertEquals(List.of("A", "Y", "B"), res.getAlphabets());
        assertEquals(List.of("&", "-", "*"), res.getSpecialCharacters());
        assertEquals("103", res.getSum());
        assertEquals("ByA", res.getConcatString());
    }

    // ─── Example C ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Example C: only multi-character alphabet tokens")
    void testExampleC() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("A", "ABCD", "DOE"));
        BfhlResponseDto res = service.processData(req);

        assertTrue(res.isSuccess());
        assertTrue(res.getOddNumbers().isEmpty());
        assertTrue(res.getEvenNumbers().isEmpty());
        assertEquals(List.of("A", "ABCD", "DOE"), res.getAlphabets());
        assertTrue(res.getSpecialCharacters().isEmpty());
        assertEquals("0", res.getSum());
        assertEquals("EoDdCbAa", res.getConcatString());
    }

    // ─── Edge Cases ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Empty data array returns zeros and empty lists")
    void testEmptyArray() {
        BfhlRequestDto req = new BfhlRequestDto(List.of());
        BfhlResponseDto res = service.processData(req);

        assertTrue(res.isSuccess());
        assertTrue(res.getOddNumbers().isEmpty());
        assertTrue(res.getEvenNumbers().isEmpty());
        assertTrue(res.getAlphabets().isEmpty());
        assertTrue(res.getSpecialCharacters().isEmpty());
        assertEquals("0", res.getSum());
        assertEquals("", res.getConcatString());
    }

    @Test
    @DisplayName("Only special characters – no numbers or letters")
    void testOnlySpecialChars() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("@", "#", "!"));
        BfhlResponseDto res = service.processData(req);

        assertTrue(res.isSuccess());
        assertTrue(res.getOddNumbers().isEmpty());
        assertTrue(res.getEvenNumbers().isEmpty());
        assertTrue(res.getAlphabets().isEmpty());
        assertEquals(List.of("@", "#", "!"), res.getSpecialCharacters());
        assertEquals("0", res.getSum());
        assertEquals("", res.getConcatString());
    }

    @Test
    @DisplayName("Zero is classified as an even number")
    void testZeroIsEven() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("0"));
        BfhlResponseDto res = service.processData(req);

        assertEquals(List.of("0"), res.getEvenNumbers());
        assertTrue(res.getOddNumbers().isEmpty());
        assertEquals("0", res.getSum());
    }

    @Test
    @DisplayName("User ID is always full_name_dob in lowercase")
    void testUserIdFormat() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("1"));
        BfhlResponseDto res = service.processData(req);

        assertEquals("john_doe_17091999", res.getUserId());
    }

    @Test
    @DisplayName("Alphabets are returned in uppercase regardless of input case")
    void testAlphabetsUppercase() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("abc", "XYZ"));
        BfhlResponseDto res = service.processData(req);

        assertEquals(List.of("ABC", "XYZ"), res.getAlphabets());
    }

    @Test
    @DisplayName("Numbers in response are returned as strings")
    void testNumbersReturnedAsStrings() {
        BfhlRequestDto req = new BfhlRequestDto(List.of("7", "10"));
        BfhlResponseDto res = service.processData(req);

        // odd_numbers and even_numbers contain original string tokens
        assertTrue(res.getOddNumbers().contains("7"));
        assertTrue(res.getEvenNumbers().contains("10"));
        // sum is also a string
        assertInstanceOf(String.class, res.getSum());
        assertEquals("17", res.getSum());
    }
}
