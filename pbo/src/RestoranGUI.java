import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class RestoranGUI extends JFrame {

    private JComboBox<String> comboMenu;
    private JTextField txtJumlah, txtNama;
    private JTextArea areaStruk;
    private JButton btnTambah, btnUpdate, btnHapus, btnProses;
    private JLabel lblHarga;

    private ArrayList<Menu> daftarMenu = new ArrayList<>();
    private ArrayList<BonusTransaksi> keranjang = new ArrayList<>();

    public RestoranGUI() {
        setTitle("Restoran Ayam");
        setSize(520, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        isiMenu();

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Nama Pembeli"));
        txtNama = new JTextField();
        panel.add(txtNama);

        panel.add(new JLabel("Menu"));
        comboMenu = new JComboBox<>();
        comboMenu.addItem("Pilih Menu");
        for (Menu m : daftarMenu)
            comboMenu.addItem(m.getNamaMenu());
        panel.add(comboMenu);

        panel.add(new JLabel("Harga"));
        lblHarga = new JLabel("Rp -");
        panel.add(lblHarga);

        panel.add(new JLabel("Jumlah"));
        txtJumlah = new JTextField();
        panel.add(txtJumlah);

        btnTambah = new JButton("Tambah");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnProses = new JButton("Proses");

        panel.add(btnTambah);
        panel.add(btnUpdate);
        panel.add(btnHapus);
        panel.add(btnProses);

        add(panel, BorderLayout.NORTH);

        areaStruk = new JTextArea();
        areaStruk.setEditable(false);
        areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(areaStruk), BorderLayout.CENTER);

        comboMenu.addActionListener(e -> {
            int i = comboMenu.getSelectedIndex();
            if (i > 0)
                lblHarga.setText("Rp " + daftarMenu.get(i - 1).getHarga());
            else
                lblHarga.setText("Rp -");
        });

        btnTambah.addActionListener(e -> tambahMenu());
        btnUpdate.addActionListener(e -> updateMenu());
        btnHapus.addActionListener(e -> hapusMenu());
        btnProses.addActionListener(e -> prosesTransaksi());
    }

    private void isiMenu() {
        daftarMenu.add(new MenuAyamGoreng());
        daftarMenu.add(new MenuAyamBakar());
        daftarMenu.add(new MenuAyamGeprek());
    }

    /* ================= STRUK ================= */
    private void renderStruk() {
        areaStruk.setText("");

        areaStruk.append("===== STRUK PEMBAYARAN =====\n\n");
        areaStruk.append("Nama Pembeli : " + txtNama.getText() + "\n\n");

        double totalHarga = 0;
        double diskon = 0;
        double pajak = 0;
        double totalBayar = 0;
        int poin = 0;

        for (BonusTransaksi t : keranjang) {
            areaStruk.append("Menu = " + t.menu.getNamaMenu()
                    + " x" + t.jumlah + "\n");

            totalHarga += t.menu.getHarga() * t.jumlah;
            diskon += t.getPotongan();
            pajak += t.getPajak();
            totalBayar += t.getTotalBayarSetelahPajak();
            poin += t.getPoin();
        }

        areaStruk.append("\n");
        areaStruk.append("Harga total = Rp " + totalHarga + "\n");
        areaStruk.append("Diskon      = Rp " + diskon + "\n");
        areaStruk.append("Pajak       = Rp " + pajak + "\n");
        areaStruk.append("----------------------------\n");
        areaStruk.append("Total       = Rp " + totalBayar + "\n");
        areaStruk.append("Poin        = " + poin + "\n");
    }

    /* ============== TAMBAH ============== */
    private void tambahMenu() {
        try {
            int index = comboMenu.getSelectedIndex();
            int jumlah = Integer.parseInt(txtJumlah.getText());

            if (index == 0)
                throw new Exception("Pilih menu");
            if (jumlah <= 0)
                throw new Exception("Jumlah tidak valid");

            Menu menu = daftarMenu.get(index - 1);

            for (int i = 0; i < keranjang.size(); i++) {
                if (keranjang.get(i).menu == menu) {
                    keranjang.set(i,
                            new BonusTransaksi(menu, keranjang.get(i).jumlah + jumlah));
                    renderStruk();
                    return;
                }
            }

            keranjang.add(new BonusTransaksi(menu, jumlah));
            renderStruk();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /* ============== UPDATE ============== */
    private void updateMenu() {
        try {
            int index = comboMenu.getSelectedIndex();
            int jumlahBaru = Integer.parseInt(txtJumlah.getText());

            if (index == 0)
                throw new Exception("Pilih menu");
            if (jumlahBaru <= 0)
                throw new Exception("Jumlah tidak valid");

            Menu menu = daftarMenu.get(index - 1);

            for (int i = 0; i < keranjang.size(); i++) {
                if (keranjang.get(i).menu == menu) {
                    keranjang.set(i, new BonusTransaksi(menu, jumlahBaru));
                    renderStruk();
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "Menu belum dipesan");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /* ============== HAPUS ============== */
    private void hapusMenu() {
        int index = comboMenu.getSelectedIndex();
        if (index == 0) {
            JOptionPane.showMessageDialog(this, "Pilih menu");
            return;
        }

        Menu menu = daftarMenu.get(index - 1);
        keranjang.removeIf(t -> t.menu == menu);
        renderStruk();
    }

    /* ============== PROSES & SIMPAN DB ============== */
    private void prosesTransaksi() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada pesanan");
            return;
        }

        String nama = txtNama.getText();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pembeli kosong");
            return;
        }

        double totalHarga = 0, diskon = 0, pajak = 0, totalBayar = 0;
        int poin = 0;

        for (BonusTransaksi t : keranjang) {
            totalHarga += t.menu.getHarga() * t.jumlah;
            diskon += t.getPotongan();
            pajak += t.getPajak();
            totalBayar += t.getTotalBayarSetelahPajak();
            poin += t.getPoin();
        }

        try (Connection conn = KoneksiDB.getConnection()) {

            String sql = "INSERT INTO transaksi " +
                    "(nama_pembeli, total_harga, diskon, pajak, total_bayar, poin) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setDouble(2, totalHarga);
            ps.setDouble(3, diskon);
            ps.setDouble(4, pajak);
            ps.setDouble(5, totalBayar);
            ps.setInt(6, poin);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Transaksi tersimpan ke database");

            keranjang.clear();
            renderStruk();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal simpan database:\n" + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new RestoranGUI().setVisible(true);
    }
}
