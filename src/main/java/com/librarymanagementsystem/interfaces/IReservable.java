package com.librarymanagementsystem.interfaces;

public interface IReservable {
    boolean reserve(String memberId);

    boolean cancelReservation();
}
