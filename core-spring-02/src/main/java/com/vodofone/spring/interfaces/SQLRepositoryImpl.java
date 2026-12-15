package com.vodofone.spring.interfaces;

import java.util.List;

public class SQLRepositoryImpl implements Repository{
    @Override
    public List<String> listAll() {
        return List.of("Subramanian","Murugan");
    }
}
