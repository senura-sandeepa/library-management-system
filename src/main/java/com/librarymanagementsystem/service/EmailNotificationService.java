package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Member;

public class EmailNotificationService implements NotificationService {

    @Override
    public void sendBorrowNotification(Member member, Book book) {
        System.out.println(
                "Email sent to " + member.getEmail()
                        + ": You borrowed " + book.getTitle()
        );
    }

    @Override
    public void sendReturnNotification(Member member, Book book) {
        System.out.println(
                "Email sent to " + member.getEmail()
                        + ": You returned " + book.getTitle()
        );
    }
}
