package com.nallani.model;

public record Registration(String username, String password, String dateOfBirth, FullName fullName,
                           Address address, String email, String phone) {}
