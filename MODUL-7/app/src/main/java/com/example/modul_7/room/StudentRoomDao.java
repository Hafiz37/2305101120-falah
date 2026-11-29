package com.example.modul_7.room;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StudentRoomDao {

    @Insert
    long insert(StudentEntity student);

    @Query("SELECT * FROM students")
    List<StudentEntity> getAll();

    @Update
    int update(StudentEntity student);

    @Delete
    int delete(StudentEntity student);
}

