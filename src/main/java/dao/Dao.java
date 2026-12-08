package dao;

import java.util.List;
import java.util.Optional;

public interface Dao<T, ID> {
    List<T> findAll();
    Optional<T> findById(ID id);
    void insert(T obj);
    boolean update(T obj);
    boolean delete(ID id);
}
