package com.example.cc.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.List;

public final class Json {

    private static final Gson GSON = new Gson();

    private Json() {
    }

    public static <T> List<T> list(String body, Class<T> type) {
        return GSON.fromJson(body, TypeToken.getParameterized(List.class, type).getType());
    }
}
