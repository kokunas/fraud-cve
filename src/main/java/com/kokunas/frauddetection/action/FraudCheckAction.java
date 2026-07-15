package com.kokunas.frauddetection.action;

import com.opensymphony.xwork2.ActionSupport;

import java.util.regex.Pattern;

/**
 * Fraud/credit-risk scoring for mortgage applications and transfers.
 * Called by bankdemo (https://github.com/kokunas/java-app-cve) before
 * approving a mortgage application or a fund transfer.
 *
 * This action itself has no known vulnerability - the reachable sink for
 * CVE-2017-5638 is the Struts2 framework's Jakarta-based Multipart parser
 * (part of struts2-core's default interceptor stack), which processes the
 * Content-Type header of every incoming request before this action code
 * ever runs. Any endpoint in an app built on a vulnerable struts2-core
 * version is exploitable this way, not just file-upload endpoints.
 */
public class FraudCheckAction extends ActionSupport {

    private static final Pattern NIF_PATTERN = Pattern.compile("^[0-9]{8}[A-Za-z]$");

    private String customerNif;
    private double amount;
    private String transactionType;

    private int fraudScore;
    private String riskLevel;
    private boolean approved;

    public String showForm() {
        return INPUT;
    }

    @Override
    public String execute() {
        int score = 0;

        if (customerNif == null || !NIF_PATTERN.matcher(customerNif.trim()).matches()) {
            score += 40;
        }

        if ("TRANSFER".equalsIgnoreCase(transactionType)) {
            if (amount > 10000) {
                score += 35;
            } else if (amount > 3000) {
                score += 15;
            }
        } else if ("MORTGAGE".equalsIgnoreCase(transactionType)) {
            if (amount > 400000) {
                score += 35;
            } else if (amount > 250000) {
                score += 15;
            }
        }

        if (amount <= 0) {
            score += 70;
        }

        this.fraudScore = Math.min(score, 100);

        if (fraudScore >= 60) {
            this.riskLevel = "HIGH";
            this.approved = false;
        } else if (fraudScore >= 30) {
            this.riskLevel = "MEDIUM";
            this.approved = true;
        } else {
            this.riskLevel = "LOW";
            this.approved = true;
        }

        return SUCCESS;
    }

    public String getCustomerNif() {
        return customerNif;
    }

    public void setCustomerNif(String customerNif) {
        this.customerNif = customerNif;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public int getFraudScore() {
        return fraudScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public boolean isApproved() {
        return approved;
    }
}
