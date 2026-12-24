package com.librarymanagementsystem.strategy;

public record LoanRules(LoanPolicy loanPolicy, FineCalculationStrategy fineStrategy) {
}
