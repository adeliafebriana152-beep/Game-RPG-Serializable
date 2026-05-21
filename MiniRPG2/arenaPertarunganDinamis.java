import java.io.*;
import java.util.Scanner;
import java.util.ArrayList;

public class arenaPertarunganDinamis {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ArrayList<musuh> gelombangMonster = new ArrayList<>();
        gelombangMonster.add(new slime());
        gelombangMonster.add(new naga());
        gelombangMonster.add(new slime());
        gelombangMonster.add(new zombie());

        System.out.println("====");
        System.out.println(" ARENA RPG 2D: GELOMBANG MONSTER ");
        System.out.println("=====\n");
        System.out.println(" AWAS! Sekelompok monster menghadang Anda!");

        boolean isBermain = true;

        while (isBermain && !gelombangMonster.isEmpty()) {
            System.out.println("\n --- STATUS MONSTER ---");
            for (int i = 0; i < gelombangMonster.size(); i++) {
                musuh m = gelombangMonster.get(i);
                System.out.println((i + 1) + "." + m.namaMusuh + "(HP:" + m.healthPoint + ")");
            }
            System.out.println("-----------------------");
            System.out.println("8. [SAVE GAME] Simpan progress pertarungan");
            System.out.println("9. [LOAD GAME] Muat progress sebelumnya");
            System.out.println("0. [EXIT] Keluar dari pertarungan");
            System.out.println("\nPilih target monster (1-" + gelombangMonster.size() + ") atau aksi lainnya: ");

            try {
                int pilihanTarget = input.nextInt();

                if (pilihanTarget == 0) {
                    System.out.println("\nAnda lari terbirit-birit dari arena...");
                    isBermain = false;
                    continue;
                } else if (pilihanTarget == 8) {
                    try (ObjectOutputStream ois = new ObjectOutputStream(new FileOutputStream("savegame_rpg.dat"))) {
                        ois.writeObject(gelombangMonster);
                        System.out.println("\n>>> BERHASIL: Game berhasil disimpan! <<<");
                    } catch (IOException e) {
                        System.out.println("\n>>> GAGAL: Terjadi kesalahan saat menyimpan Game! <<< " + e.getMessage());
                    }
                    continue;
                } else if (pilihanTarget == 9) {
                    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("savegame_rpg.dat"))) {
                        gelombangMonster = (ArrayList<musuh>) ois.readObject();
                        System.out.println("\n>>> BERHASIL: Game berhasil dimuat! <<<");
                    } catch (FileNotFoundException e) {
                        System.out.println(
                                "\n>>> GAGAL: file save game tidak ditemukan. Silahkan save game terlebih dahulu <<< ");
                    } catch (IOException | ClassNotFoundException e) {
                        System.out.println("\n>>> GAGAL: Terjadi kesalahan saat memuat file! <<< " + e.getMessage());
                    }
                    continue;
                }

                if (pilihanTarget < 1 || pilihanTarget > gelombangMonster.size()) {
                    System.out.println("Pilihan tidak valid! Anda membuang giliran.");
                    continue;
                }
                int indeksMonster = pilihanTarget - 1;
                musuh targetMonster = gelombangMonster.get(indeksMonster);

                System.out.println(" Masukkan kekuatan serangan Anda (10-100):");
                int power = input.nextInt();

                if (power < 10 || power > 100) {
                    throw new SeranganTidakValidException(
                            "Tindakakan Ilegal: Kekuatan serangan tidak valid! Harus antara 10-100!");
                }

                System.out.println("\n>>> HASIL SERANGAN ANDA <<<");
                targetMonster.terimaDamage(power);

                if (targetMonster.healthPoint <= 0) {
                    System.out.println(targetMonster.namaMusuh + " hancur menjadi debu!");
                    if (targetMonster instanceof BisaLoot) {
                        BisaLoot monsterLoot = (BisaLoot) targetMonster;
                        monsterLoot.jatuhkanItem();
                    }
                    gelombangMonster.remove(indeksMonster);
                }
            } catch (Exception e) {
                System.out.println("\n Terjadi Kesalahan input, silahkan coba lagi.");
                input.nextLine();
                continue;
            }

            if (gelombangMonster.isEmpty()) {
                System.out.println("\n SELAMAT! semua monstertelah dibersihkan!");
                break;
            }

            System.out.println("\n<<< GILIRAN MONSTER MEMBALAS >>>");
            for (int i = 0; i < gelombangMonster.size(); i++) {
                if (gelombangMonster.get(i).healthPoint > 0) {
                    musuh monsterAktif = gelombangMonster.get(i);
                    monsterAktif.suaraKhas();

                    if (monsterAktif instanceof BisaTerbang) {
                        System.out.println(" [PERINGATAN! SERANGAN UDARA TERDETEKSI] ");
                        BisaTerbang monsterTerbang = (BisaTerbang) monsterAktif;
                        monsterTerbang.lepasLandas();
                        monsterTerbang.seranganUdara();
                    } else {
                        monsterAktif.serangPemain();
                    }

                } else {
                    System.out.println(gelombangMonster.get(i).namaMusuh + " sudah mati dan tidak bisa menyerang.");
                    if (gelombangMonster.get(i) instanceof BisaLoot) {
                        BisaLoot monsterLoot = (BisaLoot) gelombangMonster.get(i);
                        monsterLoot.jatuhkanItem();
                    }
                }
            }
            System.out.println("------------------------------------");
            boolean semuaMati = true;
            for (int i = 0; i < gelombangMonster.size(); i++) {
                if (gelombangMonster.get(i).healthPoint > 0) {
                    semuaMati = false;
                    break;
                }
            }
            if (semuaMati) {
                System.out.println(" SELAMAT! Anda telah menyapu bersih gelombang monster ini!");
                isBermain = false;
            }

        }
        input.close();
        System.out.println("Permainan Berakhir.");
    }
}
