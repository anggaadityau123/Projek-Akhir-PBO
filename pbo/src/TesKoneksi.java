import java.sql.Connection;

public class TesKoneksi {
    public static void main(String[] args) {
        Connection conn = KoneksiDB.getConnection();

        if (conn != null) {
            System.out.println("KONEKSI BERHASIL");
        } else {
            System.out.println("KONEKSI GAGAL");
        }
    }
}
