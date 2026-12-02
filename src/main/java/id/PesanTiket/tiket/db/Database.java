package id.PesanTiket.tiket.db;
 
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import id.PesanTiket.tiket.util.AppException;
 
/**
 * Pembuat koneksi JDBC. Konfigurasi dibaca dari file db.properties di folder kerja;
 * bila tidak ada, dipakai db.properties bawaan di dalam JAR (src/main/resources).
 */
public final class Database {
 
    private static final Properties PROPS = new Properties();
    private static boolean sudahDibaca = false;
 
    private Database() { }
 
    private static synchronized void bacaKonfigurasi() throws AppException {
        if (sudahDibaca) {
            return;
        }
        Path luar = Paths.get("db.properties");
        try {
            if (Files.exists(luar)) {
                try (InputStream in = Files.newInputStream(luar)) {
                    PROPS.load(in);
                }
            } else {
                try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
                    if (in == null) {
                        throw new AppException("File db.properties tidak ditemukan.");
                    }
                    PROPS.load(in);
                }
            }
            sudahDibaca = true;
        } catch (IOException e) {
            throw new AppException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
    }
 
    public static Connection getConnection() throws AppException {
        bacaKonfigurasi();
        try {
            return DriverManager.getConnection(
                    PROPS.getProperty("db.url"),
                    PROPS.getProperty("db.user"),
                    PROPS.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new AppException("Tidak dapat terhubung ke database MySQL.\n"
                    + "Pastikan MySQL berjalan dan db.properties sudah benar.\n"
                    + "Detail: " + e.getMessage(), e);
        }
    }
 
    /** Ubah SQLException menjadi AppException dengan pesan ramah. */
    public static AppException bungkus(SQLException e) {
        return new AppException("Terjadi kesalahan database: " + e.getMessage(), e);
    }
 
    public static boolean duplikat(SQLException e) {
        return e.getErrorCode() == 1062;
    }
 
    public static boolean dipakaiTabelLain(SQLException e) {
        return e.getErrorCode() == 1451 || e.getErrorCode() == 1452;
    }
}
