package com.bank;

import com.bank.dto.TransactionDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests to verify that transaction DTOs do not cause recursive JSON serialization.
 */
class TransactionDtoSerializationTest {

    @Test
    void transactionDtoShouldNotContainNestedAccountObject() {
        // Arrange: Create a TransactionDto with account number
        TransactionDto dto = new TransactionDto(1, "DEPOSIT", 100.0, "2024-01-15 10:30:00", 123456789012L);

        // Act: Serialize and deserialize
        ObjectMapper mapper = new ObjectMapper();
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);

        try {
            String json = mapper.writeValueAsString(dto);
            TransactionDto result = mapper.readValue(json, TransactionDto.class);

            // Assert: Transaction should have expected fields
            assertThat(result.getTid()).isEqualTo(1);
            assertThat(result.getTraType()).isEqualTo("DEPOSIT");
            assertThat(result.getTraAmount()).isEqualTo(100.0);
            assertThat(result.getTraDate()).isEqualTo("2024-01-15 10:30:00");
            assertThat(result.getAccno()).isEqualTo(123456789012L);
        } catch (Exception e) {
            throw new RuntimeException("Serialization failed", e);
        }
    }

    @Test
    void transactionDtoJsonShouldNotContainAccountProperties() {
        TransactionDto dto = new TransactionDto(1, "WITHDRAW", 50.0, "2024-01-15 11:00:00", 987654321098L);

        ObjectMapper mapper = new ObjectMapper();
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);

        try {
            String json = mapper.writeValueAsString(dto);

            // Verify JSON does not contain nested account object structure
            assertThat(json).contains("\"tid\":1");
            assertThat(json).contains("\"traType\":\"WITHDRAW\"");
            assertThat(json).contains("\"traAmount\":50.0");
            assertThat(json).contains("\"traDate\":\"2024-01-15 11:00:00\"");
            assertThat(json).contains("\"accno\":987654321098");

            // Verify no nested "account" object in JSON
            assertThat(json).doesNotContain("\"account\":");
            assertThat(json).doesNotContain("\"user\":");
            assertThat(json).doesNotContain("\"tlist\":");
        } catch (Exception e) {
            throw new RuntimeException("Serialization failed", e);
        }
    }
}