package com.bank.dto;

/**
 * Data Transfer Object for transaction history responses.
 * Used to avoid circular JSON serialization between Account and TraHistory entities.
 */
public class TransactionDto {
    private Integer tid;
    private String traType;
    private Double traAmount;
    private String traDate;
    private Long accno; // Simple account identifier, not the full Account entity

    // Constructors
    public TransactionDto() {}

    public TransactionDto(Integer tid, String traType, Double traAmount, String traDate, Long accno) {
        this.tid = tid;
        this.traType = traType;
        this.traAmount = traAmount;
        this.traDate = traDate;
        this.accno = accno;
    }

    // Getters and Setters
    public Integer getTid() {
        return tid;
    }

    public void setTid(Integer tid) {
        this.tid = tid;
    }

    public String getTraType() {
        return traType;
    }

    public void setTraType(String traType) {
        this.traType = traType;
    }

    public Double getTraAmount() {
        return traAmount;
    }

    public void setTraAmount(Double traAmount) {
        this.traAmount = traAmount;
    }

    public String getTraDate() {
        return traDate;
    }

    public void setTraDate(String traDate) {
        this.traDate = traDate;
    }

    public Long getAccno() {
        return accno;
    }

    public void setAccno(Long accno) {
        this.accno = accno;
    }
}