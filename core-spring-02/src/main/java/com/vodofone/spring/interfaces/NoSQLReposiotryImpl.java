package com.vodofone.spring.interfaces;

import java.util.List;

public class NoSQLReposiotryImpl implements Repository{
    @Override
    public List<String> listAll() {
        return List.of("abc","dbc");
    }
}
