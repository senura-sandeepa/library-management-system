package com.library.solid.isp;

public interface IReservable {
    void reserve(String memberId);
    void cancelReservation();
}
