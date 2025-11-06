import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Selamat datang di restoran kami!\n");

        Restoran resto = new Restoran();
        Restoran.Menu menu = resto.new Menu();
        Restoran.Manajemen mgmt = resto.new Manajemen();

        while (true) {
            System.out.println("====================");
            System.out.println("  APLIKASI RESTORAN");
            System.out.println("====================");
            System.out.println("1. Menu Pelanggan");
            System.out.println("2. Pengelolaan Menu");
            System.out.println("0. Keluar");

            int pilih;
            while (true) {
                System.out.print("Pilih menu: ");
                String line = sc.nextLine().trim();
                try {
                    pilih = Integer.parseInt(line);
                    if (pilih < 0 || pilih > 2) {
                        System.out.println("Input harus antara 0 - 2. Coba lagi.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input bukan angka yang valid. Coba lagi.");
                }
            }

            if (pilih == 0) {
                System.out.println("Terima kasih! Sampai jumpa.");
                break;
            }

            if (pilih == 1) {
                System.out.println("\n===== MENU PELANGGAN =====");
                Restoran.Menu.tampilkanMenu();
                Restoran.Menu.Pesanan[] pesanan = menu.pesanDariUser();

                if (pesanan == null || pesanan.length == 0) {
                    System.out.println("Tidak ada pesanan.");
                } else {
                    menu.cetakStruk(pesanan);
                }
            } else if (pilih == 2) {
                mgmt.tampilkanMenuPengelolaan(sc);
            }

            System.out.println();

        }

    }
}

class Restoran {

    static final double BIAYA_PAJAK = 0.10;
    static final double BIAYA_PELAYANAN = 20000.0;
    static final double SYARAT_DISKON = 100000.0;
    static final double DISKON = 0.10;
    static final double SYARAT_PENAWARAN_B1G1 = 50000.0;
    static final int MAKSIMAL_PEMESANAN = 4;

    enum Kategori {
        Makanan,
        Minuman
    }

    public class Menu {

        static class Item {
            String nama;
            Double harga;
            Kategori kategori;

            public Item(String nama, Double harga, Kategori kategori) {
                this.nama = nama;
                this.harga = harga;
                this.kategori = kategori;
            }
        }

        public class Pesanan {
            Item item;
            Integer jumlah;

            public Pesanan(Item item, Integer jumlah) {
                this.item = item;
                this.jumlah = jumlah;
            }
        }

        static java.util.List<Item> daftarMenu = new java.util.ArrayList<>(
                java.util.Arrays.asList(
                        new Item("Nasi Goreng", 25000.0, Kategori.Makanan),
                        new Item("Mie Ayam", 23000.0, Kategori.Makanan),
                        new Item("Rendang", 28000.0, Kategori.Makanan),
                        new Item("Sate", 25000.0, Kategori.Makanan),
                        new Item("Bakso", 28000.0, Kategori.Makanan),
                        new Item("Es Teh", 5000.0, Kategori.Minuman),
                        new Item("Es Cendol", 15000.0, Kategori.Minuman),
                        new Item("Es Teler", 20000.0, Kategori.Minuman),
                        new Item("Soda Gembira", 25000.0, Kategori.Minuman),
                        new Item("Kopi", 10000.0, Kategori.Minuman)));

        static void tampilkanMenu() {
            if (daftarMenu.isEmpty()) {
                System.out.println("(Belum ada menu)");
                return;
            }

            // Bagian Minuman
            System.out.println("Minuman:");
            boolean adaMinuman = false;
            for (int i = 0; i < daftarMenu.size(); i++) {
                Item m = daftarMenu.get(i);
                if (m.kategori == Restoran.Kategori.Minuman) {
                    adaMinuman = true;
                    System.out.println("[" + (i + 1) + "] " + m.nama + " - " + m.harga);
                }
            }
            if (!adaMinuman) {
                System.out.println("(Tidak ada)");
            }

            // Spasi pemisah
            System.out.println();

            // Bagian Makanan
            System.out.println("Makanan:");
            boolean adaMakanan = false;
            for (int i = 0; i < daftarMenu.size(); i++) {
                Item m = daftarMenu.get(i);
                if (m.kategori == Restoran.Kategori.Makanan) {
                    adaMakanan = true;
                    System.out.println("[" + (i + 1) + "] " + m.nama + " - " + m.harga);
                }
            }
            if (!adaMakanan) {
                System.out.println("(Tidak ada)");
            }
        }

        static void tambahMenu(Item baru) {
            if (baru == null)
                throw new IllegalArgumentException("Item tidak boleh null");
            if (baru.harga <= 0)
                throw new IllegalArgumentException("Harga harus > 0");
            daftarMenu.add(baru);
        }

        static void ubahHarga(int index1Based, double hargaBaru) {
            if (index1Based < 1 || index1Based > daftarMenu.size())
                throw new IllegalArgumentException("Index tidak valid");
            if (hargaBaru <= 0)
                throw new IllegalArgumentException("Harga harus > 0");
            daftarMenu.get(index1Based - 1).harga = hargaBaru;
        }

        static void hapusMenu(int index1Based) {
            if (index1Based < 1 || index1Based > daftarMenu.size())
                throw new IllegalArgumentException("Index tidak valid");
            daftarMenu.remove(index1Based - 1);
        }

        public static Item cariItem(String nama) {
            for (Item item : daftarMenu) {
                if (item.nama.equalsIgnoreCase(nama)) {
                    return item;
                }
            }
            return null;
        }

        public void cetakStruk(Pesanan[] pesanan) {
            Scanner sc = new Scanner(System.in);

            double subtotalAwal = 0;
            for (Pesanan p : pesanan) {
                subtotalAwal += p.item.harga * p.jumlah;
            }

            Item b1g1ItemDipilih = null;
            double tambahanMinumanGross = 0.0;
            double potonganB1g1 = 0.0;

            if (subtotalAwal > Restoran.SYARAT_PENAWARAN_B1G1) {
                System.out.println("\nSelamat, Anda mendapatkan penawaran BELI 1 GRATIS 1 khusus MINUMAN!");
                System.out.print("Apakah Anda ingin membeli satu minuman dengan promo tersebut? (y/n): ");
                String jawab = sc.nextLine().trim().toLowerCase();

                if (jawab.equals("y")) {
                    List<Item> daftarMinuman = new ArrayList<>();
                    for (Item it : daftarMenu) {
                        if (it.kategori == Kategori.Minuman)
                            daftarMinuman.add(it);
                    }
                    System.out.println("\nPilih minuman untuk promo B1G1 (ketik nomornya):");
                    for (int i = 0; i < daftarMinuman.size(); i++) {
                        Item m = daftarMinuman.get(i);
                        System.out.printf("%2d. %-15s - Rp %.0f%n", (i + 1), m.nama, m.harga);
                    }
                    System.out.print("Nomor minuman: ");
                    String inp = sc.nextLine().trim();

                    try {
                        int idx = Integer.parseInt(inp) - 1;
                        if (idx >= 0 && idx < daftarMinuman.size()) {
                            b1g1ItemDipilih = daftarMinuman.get(idx);
                            tambahanMinumanGross = b1g1ItemDipilih.harga * 2;
                            potonganB1g1 = b1g1ItemDipilih.harga;
                        } else {
                            System.out.println("Input nomor tidak valid. Promo diabaikan.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Input bukan angka. Promo diabaikan.");
                    }
                } else {
                    // Ditolak: hanya tampilkan sebagai penawaran di struk
                }
            }

            double subtotalSebelumPotongan = subtotalAwal + tambahanMinumanGross;
            double setelahB1g1 = subtotalSebelumPotongan - potonganB1g1;

            double potonganDiskon = 0;
            if (setelahB1g1 > Restoran.SYARAT_DISKON) {
                potonganDiskon = setelahB1g1 * Restoran.DISKON;
            }
            double setelahDiskon = setelahB1g1 - potonganDiskon;

            double pajak = setelahDiskon * Restoran.BIAYA_PAJAK;
            double totalAkhir = setelahDiskon + pajak + Restoran.BIAYA_PELAYANAN;

            // === Cetak Struk ===
            System.out.println("\n=========== STRUK PEMBAYARAN ===========");

            for (Pesanan p : pesanan) {
                System.out.printf("%-18s x%-2d = Rp %.0f%n",
                        p.item.nama, p.jumlah, p.item.harga * p.jumlah);
            }
    
            if (b1g1ItemDipilih != null) {
                System.out.printf("%-18s x2  = Rp %.0f%n",
                        (b1g1ItemDipilih.nama + " (Promo)"), tambahanMinumanGross);
            }

            System.out.println("------------------------------------------");
            System.out.printf("Subtotal                        : Rp %.0f%n", subtotalSebelumPotongan);

            if (subtotalAwal > Restoran.SYARAT_PENAWARAN_B1G1) {
                if (b1g1ItemDipilih != null) {
                    System.out.printf("Promo Minuman (B1G1)            : -Rp %.0f (untuk %s)%n", potonganB1g1,
                            b1g1ItemDipilih.nama);
                } else {
                    System.out.println("Promo Minuman (B1G1)            : Tersedia (tidak digunakan)");
                }
            } else {
                System.out.println("Promo Minuman (B1G1)            : Tidak memenuhi syarat");
            }

            System.out.printf(
                    "Diskon %.0f%% (>Rp %,.0f)               : -Rp %,.0f%n",
                    Restoran.DISKON * 100, Restoran.SYARAT_DISKON, potonganDiskon);

            System.out.printf(
                    "Pajak %.0f%%                        : Rp %,.0f%n",
                    Restoran.BIAYA_PAJAK * 100, pajak);
            System.out.printf("Biaya Pelayanan                 : Rp %.0f%n", Restoran.BIAYA_PELAYANAN);
            System.out.println("------------------------------------------");
            System.out.printf("TOTAL AKHIR                     : Rp %.0f%n", totalAkhir);
            System.out.println("==========================================\n");
        }

        public Pesanan[] pesanDariUser() {
            Scanner sc = new Scanner(System.in);
            List<Pesanan> daftarPesanan = new ArrayList<>();

            System.out.println("=== PEMESANAN MENU ===");
            System.out.println("Silakan ketik nama menu dan jumlahnya (maksimal 4 menu).");
            System.out.println("Format: Nama Menu = jumlah");
            System.out.println("Contoh: Nasi Goreng = 2");
            System.out.println("Tekan ENTER kosong jika sudah selesai.\n");
            System.out.println("=== KETENTUAN PROMO HARI INI ===");
            System.out.printf(
                    "Untuk pembelian dengan total lebih dari Rp %,.0f akan mendapatkan penawaran (B1G1) BELI 1 GRATIS 1.\n",
                    SYARAT_PENAWARAN_B1G1);
            System.out.printf("Untuk pembelian dengan total lebih dari Rp %,.0f akan mendapatkan diskon %.0f%%.%n",
                    SYARAT_DISKON, DISKON * 100);

            int count = 0;
            while (count < MAKSIMAL_PEMESANAN) {
                System.out.print("Pesanan ke-" + (count + 1) + ": ");
                String input = sc.nextLine().trim();

                if (input.isEmpty())
                    break;

                String[] parts = input.split("=");
                if (parts.length != 2) {
                    System.out.println("Format salah! Gunakan format: Nama Menu = jumlah");
                    continue;
                }

                String namaMenu = parts[0].trim();
                String jumlahStr = parts[1].trim();

                Item item = cariItem(namaMenu);
                if (item == null) {
                    System.out.println("Menu \"" + namaMenu + "\" tidak ditemukan. Coba lagi.");
                    continue;
                }

                int jumlah;
                try {
                    jumlah = Integer.parseInt(jumlahStr);
                    if (jumlah <= 0) {
                        System.out.println("Jumlah harus lebih dari 0!");
                        continue;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Jumlah tidak valid! Harus angka.");
                    continue;
                }

                daftarPesanan.add(new Pesanan(item, jumlah));
                count++;

                if (count < MAKSIMAL_PEMESANAN) {
                    System.out.print("Tambah pesanan lagi? (y/n): ");
                    String lanjut = sc.nextLine().trim().toLowerCase();
                    if (!lanjut.equals("y"))
                        break;
                } else {
                    System.out.println("Anda sudah mencapai batas maksimum 4 pesanan.");
                }
            }

            Pesanan[] pesananArray = new Pesanan[daftarPesanan.size()];
            return daftarPesanan.toArray(pesananArray);
        }

    }

    class Manajemen {

        Manajemen() {
        }

        void tampilkanMenuPengelolaan(java.util.Scanner sc) {
            while (true) {
                System.out.println("===== PENGELOLAAN MENU (OWNER) =====");
                System.out.println("1. Tambah Menu Baru");
                System.out.println("2. Ubah Harga Menu");
                System.out.println("3. Hapus Menu");
                System.out.println("4. Lihat Daftar Menu");
                System.out.println("0. Kembali");

                int pilih;
                while (true) {
                    System.out.print("Pilih: ");
                    String line = sc.nextLine().trim();
                    try {
                        pilih = Integer.parseInt(line);
                        if (pilih < 0 || pilih > 4) {
                            System.out.println("Input harus antara 0 - 4. Coba lagi.");
                            continue;
                        }
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Input bukan angka yang valid. Coba lagi.");
                    }
                }

                if (pilih == 0)
                    return;
                switch (pilih) {
                    case 1 -> tambahMenuBaru(sc);
                    case 2 -> ubahHargaMenu(sc);
                    case 3 -> hapusMenu(sc);
                    case 4 -> Menu.tampilkanMenu();
                }
            }
        }

        private void tambahMenuBaru(java.util.Scanner sc) {
            System.out.println("--- Tambah Menu Baru ---");
            String nama;
            while (true) {
                System.out.print("Nama menu  : ");
                nama = sc.nextLine().trim();
                if (!nama.isEmpty())
                    break;
                System.out.println("Input tidak boleh kosong. Coba lagi.");
            }

            Restoran.Kategori kategori;
            while (true) {
                System.out.println("Pilih kategori:");
                System.out.println("1. Makanan");
                System.out.println("2. Minuman");
                System.out.print("Pilihan: ");
                String line = sc.nextLine().trim();
                if ("1".equals(line)) {
                    kategori = Restoran.Kategori.Makanan;
                    break;
                }
                if ("2".equals(line)) {
                    kategori = Restoran.Kategori.Minuman;
                    break;
                }
                System.out.println("Pilihan tidak valid. Coba lagi.");
            }

            double harga;
            while (true) {
                System.out.print("Harga (Rp): ");
                String line = sc.nextLine().trim().replace(",", ".");
                try {
                    harga = Double.parseDouble(line);
                    if (harga <= 0) {
                        System.out.println("Nilai harus > 0. Coba lagi.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input bukan angka desimal yang valid. Coba lagi.");
                }
            }

            System.out.println("Data yang akan ditambahkan:");
            System.out.println("Nama     : " + nama);
            System.out.println("Kategori : " + kategori);
            System.out.println("Harga    : " + harga);
            System.out.print("Ketik 'Ya' untuk konfirmasi tambah: ");
            String ans = sc.nextLine().trim();
            if (ans.equalsIgnoreCase("Ya")) {
                // Jika Item non-static: ganti dengan menuRef.new Item(...)
                Menu.Item baru = new Menu.Item(nama, harga, kategori);
                Menu.tambahMenu(baru);
                System.out.println("Berhasil menambahkan menu.");
            } else {
                System.out.println("Dibatalkan. Tidak ada perubahan.");
            }
        }

        private void ubahHargaMenu(java.util.Scanner sc) {
            if (Menu.daftarMenu.isEmpty()) {
                System.out.println("Belum ada menu.");
                return;
            }
            System.out.println("--- Ubah Harga Menu ---");
            Menu.tampilkanMenu();

            int idx;
            while (true) {
                System.out.print("Masukkan nomor menu (0 untuk kembali): ");
                String line = sc.nextLine().trim();
                try {
                    idx = Integer.parseInt(line);
                    if (idx == 0)
                        return;
                    if (idx < 1 || idx > Menu.daftarMenu.size()) {
                        System.out.println("Index tidak valid. Coba lagi.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input bukan angka yang valid. Coba lagi.");
                }
            }

            var target = Menu.daftarMenu.get(idx - 1);
            System.out.println("Anda memilih: " + target.nama + " (Saat ini: " + target.harga + ")");

            double hargaBaru;
            while (true) {
                System.out.print("Harga baru (Rp): ");
                String line = sc.nextLine().trim().replace(",", ".");
                try {
                    hargaBaru = Double.parseDouble(line);
                    if (hargaBaru <= 0) {
                        System.out.println("Nilai harus > 0. Coba lagi.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input bukan angka desimal yang valid. Coba lagi.");
                }
            }

            System.out.println("Konfirmasi perubahan harga:");
            System.out.println("Menu  : " + target.nama);
            System.out.println("Dari  : " + target.harga);
            System.out.println("Menjadi: " + hargaBaru);
            System.out.print("Ketik 'Ya' untuk konfirmasi ubah: ");
            String ans = sc.nextLine().trim();
            if (ans.equalsIgnoreCase("Ya")) {
                Menu.ubahHarga(idx, hargaBaru);
                System.out.println("Harga berhasil diubah.");
            } else {
                System.out.println("Dibatalkan. Tidak ada perubahan.");
            }
        }

        private void hapusMenu(java.util.Scanner sc) {
            if (Menu.daftarMenu.isEmpty()) {
                System.out.println("Belum ada menu.");
                return;
            }
            System.out.println("--- Hapus Menu ---");
            Menu.tampilkanMenu();

            int idx;
            while (true) {
                System.out.print("Masukkan nomor menu (0 untuk kembali): ");
                String line = sc.nextLine().trim();
                try {
                    idx = Integer.parseInt(line);
                    if (idx == 0)
                        return;
                    if (idx < 1 || idx > Menu.daftarMenu.size()) {
                        System.out.println("Index tidak valid. Coba lagi.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Input bukan angka yang valid. Coba lagi.");
                }
            }

            var target = Menu.daftarMenu.get(idx - 1);
            System.out.println("Anda memilih: " + target.nama + " - " + target.harga);
            System.out.print("Ketik 'Ya' untuk konfirmasi hapus: ");
            String ans = sc.nextLine().trim();
            if (ans.equalsIgnoreCase("Ya")) {
                Menu.hapusMenu(idx);
                System.out.println("Menu berhasil dihapus.");
            } else {
                System.out.println("Dibatalkan. Tidak ada perubahan.");
            }
        }


    }

}
