public class Menu {
    private String namaMenu;
    private int harga;

    public Menu(String namaMenu, int harga) {
        this.namaMenu = namaMenu;
        this.harga = harga;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public int getHarga() {
        return harga;
    }
}

/* ===== TURUNAN MENU ===== */

class MenuAyamGoreng extends Menu {
    public MenuAyamGoreng() {
        super("Ayam Goreng", 15000);
    }
}

class MenuAyamBakar extends Menu {
    public MenuAyamBakar() {
        super("Ayam Bakar", 17000);
    }
}

class MenuAyamGeprek extends Menu {
    public MenuAyamGeprek() {
        super("Ayam Geprek", 20000);
    }
}
