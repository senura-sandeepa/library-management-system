package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Member;

/** Notification boundary used by library operations. */
public interface NotificationService {
    void sendBorrowNotification(Member member, Book book);

    void sendReturnNotification(Member member, Book book);
}
