package com.example.sharedoffice.repository;

import com.example.sharedoffice.model.Room;

import java.util.List;

public interface RoomRepository {
    List<Room> getAll();
    Room getById(long id);
}
