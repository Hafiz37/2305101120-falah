package com.example.modul_8.model;

public class StudentRequest {
    private final String name, nim, prodi;
    private final int age;
    public StudentRequest(String name, String nim, String prodi, int age) {
        this.name = name; this.nim = nim; this.prodi = prodi; this.age = age;
    }
}
