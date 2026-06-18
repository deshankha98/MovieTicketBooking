package com.movieticketbooking.service;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class IDGeneratorService {

    public String createID() {
        return UUID.randomUUID().toString();
    }
}
