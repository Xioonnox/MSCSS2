package com.musicschool.dao;

import com.musicschool.exception.DataException;
import java.util.List;

/** Common contract for all data-access objects. */
public interface CrudDao<T> {
    void add(T item) throws DataException;
    void update(T item) throws DataException;
    void delete(int id) throws DataException;
    List<T> findAll() throws DataException;
}
