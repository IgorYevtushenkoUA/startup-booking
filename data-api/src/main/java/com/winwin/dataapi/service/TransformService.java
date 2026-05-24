package com.winwin.dataapi.service;

import org.springframework.stereotype.Service;

@Service
public class TransformService {

    public String transform(String input) {
        return new StringBuilder(input)
                .reverse()
                .toString()
                .toUpperCase();
    }
}
