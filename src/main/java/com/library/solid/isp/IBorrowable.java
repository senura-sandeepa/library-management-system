package com.library.solid.isp;

public interface IBorrowable {
    void borrowItem(String memberId);
    void returnItem();
    void renewLoan();
}
