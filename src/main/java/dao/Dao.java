package dao;

import java.util.List;

// <T> artinya "tipe data apa saja", misalnya Konser atau Pelanggan
public interface Dao<T> {
    List<T> findAll();
    void insert(T data);
    void update(T data);
    void delete(int id);
}
