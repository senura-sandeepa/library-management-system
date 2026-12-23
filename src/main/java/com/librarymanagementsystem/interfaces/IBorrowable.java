package com.librarymanagementsystem.interfaces;

public interface IBorrowable {
    boolean borrowItem(String memberId);

    boolean returnItem();

    boolean renewLoan();
}
