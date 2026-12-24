package com.librarymanagementsystem.strategy;

/** Supplies the configured loan and fine rules for a member type. */
public interface LoanRulesProvider {
    LoanRules rulesFor(String memberType);
}
