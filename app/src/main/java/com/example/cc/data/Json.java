package com.example.cc.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.List;

/**
 * Small helpers for reading values out of Gson JsonObjects without null checks everywhere.
 * Uses Gson by Google (https://github.com/google/gson).
 */
public final class Json {

    private static final Gson GSON = new Gson();

    private Json() {
    }

    public static <T> List<T> list(String body, Class<T> type) {
        return GSON.fromJson(body, TypeToken.getParameterized(List.class, type).getType());
    }
}
