package com.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "transaction_history")
public class TraHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer tid;

    private String traType;
    private Double traAmount;
    private String traDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    // Constructors
    public TraHistory() {}

    public TraHistory(String traType, Double traAmount, String traDate) {
        this.traType = traType;
        this.traAmount = traAmount;
        this.traDate = traDate;
    }

    public TraHistory(String traType, Double traAmount, String traDate, Account account) {
        this.traType = traType;
        this.traAmount = traAmount;
        this.traDate = traDate;
        this.account = account;
    }

    // Getters and Setters
    public Integer getTid() { return tid; }
    public void setTid(Integer tid) { this.tid = tid; }

    public String getTraType() { return traType; }
    public void setTraType(String traType) { this.traType = traType; }

    public Double getTraAmount() { return traAmount; }
    public void setTraAmount(Double traAmount) { this.traAmount = traAmount; }

    public String getTraDate() { return traDate; }
    public void setTraDate(String traDate) { this.traDate = traDate; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
}