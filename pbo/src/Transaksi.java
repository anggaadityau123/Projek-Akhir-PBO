public class Transaksi {

    protected Menu menu;
    protected int jumlah;
    protected double potongan;
    protected double totalAkhir;
    protected int poin;

    public Transaksi(Menu menu, int jumlah) {
        if (menu == null)
            throw new IllegalArgumentException("Menu tidak boleh kosong");
        if (jumlah <= 0)
            throw new IllegalArgumentException("Jumlah tidak valid");

        this.menu = menu;
        this.jumlah = jumlah;
        hitungSemua();
    }

    protected void hitungSemua() {
        int totalBayar = menu.getHarga() * jumlah;
        potongan = hitungDiskon(totalBayar);
        totalAkhir = totalBayar - potongan;
        poin = hitungPoin((int) totalAkhir);
    }

    protected double hitungDiskon(int totalBayar) {
        if (totalBayar >= 100000)
            return totalBayar * 0.15;
        else if (totalBayar >= 50000)
            return totalBayar * 0.10;
        else if (totalBayar >= 25000)
            return totalBayar * 0.05;
        else
            return 0;
    }

    protected int hitungPoin(int total) {
        if (total < 50000)
            return 0;
        return 1 + hitungPoin(total - 50000);
    }

    public double getPotongan() {
        return potongan;
    }

    public double getTotalAkhir() {
        return totalAkhir;
    }

    public int getPoin() {
        return poin;
    }
}

interface HitungPajak {
    double PAJAK = 0.10;

    double hitungPajak(double total);
}

class BonusTransaksi extends Transaksi implements HitungPajak {

    private double pajak;
    private String bonus;

    public BonusTransaksi(Menu menu, int jumlah) {
        super(menu, jumlah);
        pajak = hitungPajak(totalAkhir);
        tentukanBonus();
    }

    @Override
    public double hitungPajak(double total) {
        return total * PAJAK;
    }

    private void tentukanBonus() {
        if (totalAkhir > 100000)
            bonus = "Minuman gratis!";
        else if (totalAkhir > 50000)
            bonus = "Es teh manis gratis!";
        else
            bonus = "Tidak ada bonus";
    }

    public double getPajak() {
        return pajak;
    }

    public double getTotalBayarSetelahPajak() {
        return totalAkhir + pajak;
    }

    public String getBonus() {
        return bonus;
    }
}
