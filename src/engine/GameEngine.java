package engine;

import models.Enemy;
import models.Item;
import models.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Class GameEngine
 * Mengelola alur permainan (mulai -> bertarung -> menang/kalah -> selesai) serta I/O console.
 */
public class GameEngine {
    private Player player;
    private List<Enemy> enemies;
    private Scanner scanner;

    public GameEngine() {
        this.scanner = new Scanner(System.in);
        this.enemies = new ArrayList<>();
    }

    // Inisialisasi ulang player dan 3 lantai musuh di Crimson Spire
    private void initGame(String playerName) {
        String validName = (playerName == null || playerName.isEmpty()) ? "Ashen Knight" : playerName;
        this.player = new Player(validName);

        this.enemies.clear();
        this.enemies.add(new Enemy("Ash Goblin", 50, 12, 2, "Guardian", 100, "Cinder Ambush"));
        this.enemies.add(new Enemy("Obsidian Knight", 80, 16, 4, "Guardian", 250, "Iron Cleave"));
        this.enemies.add(new Enemy("Ignis Wyrm", 120, 22, 6, "Boss", 500, "Crimson Breath"));
    }

    public void start() {
        boolean playAgain = true;

        while (playAgain) {
            System.out.println("\n==================================================");
            System.out.println("     EMBERFALL: TRIAL OF THE CRIMSON SPIRE        ");
            System.out.println("==================================================");
            System.out.print("Masukkan nama pahlawanmu: ");
            String nameInput = scanner.nextLine().trim();

            initGame(nameInput);
            System.out.println("\nSelamat datang, " + player.getName() + "!");
            System.out.println("Taklukkan 3 penjaga Crimson Spire untuk meraih kemenangan.");

            // Loop pertarungan tiap lantai
            for (int i = 0; i < enemies.size(); i++) {
                Enemy currentEnemy = enemies.get(i);
                System.out.println("\n>>> LANTAI " + (i + 1) + ": " + currentEnemy.getName() + " menghadang! <<<");

                boolean wonFloor = battle(currentEnemy);
                if (!wonFloor) {
                    break; // Player kalah, akhiri pendakian
                }

                player.addScore(currentEnemy.getRewardScore());
                System.out.println("\n[+] " + currentEnemy.getName() + " tumbang! (+"
                        + currentEnemy.getRewardScore() + " Score)");

                // Level up jika masih ada lantai berikutnya
                if (i < enemies.size() - 1) {
                    player.levelUp();
                    System.out.println("[+] LEVEL UP! Sekarang Level " + player.getLevel()
                            + " (+20 Max HP, +4 ATK, +1 Crimson Potion).");
                }
            }

            // Kondisi akhir: Menang atau Kalah
            System.out.println("\n==================================================");
            if (player.isAlive()) {
                System.out.println("  VICTORY! " + player.getName().toUpperCase() + " MENAKLUKKAN CRIMSON SPIRE!");
            } else {
                System.out.println("  GAME OVER! " + player.getName() + " gugur di dalam Spire.");
            }
            System.out.println("  Skor Akhir: " + player.getScore());
            System.out.println("==================================================\n");

            System.out.print("Ingin mencoba lagi? (y/n): ");
            String retry = scanner.nextLine().trim();
            playAgain = retry.equalsIgnoreCase("y");
        }

        System.out.println("Terima kasih telah bermain EMBERFALL!");
        scanner.close();
    }

    private boolean battle(Enemy enemy) {
        while (player.isAlive() && enemy.isAlive()) {
            player.setDefending(false);

            System.out.println("\n--------------------------------------------------");
            System.out.println("Player : " + player.getStatus());
            System.out.println("Enemy  : " + enemy.getStatus());
            System.out.println("--------------------------------------------------");
            System.out.println("Choose action: [1] Attack  [2] Ember Slash (15 MP)  [3] Use Item  [4] Guard");
            System.out.print("Pilihan aksi (1-4): ");

            String choice = scanner.nextLine().trim();
            boolean turnCompleted = false;

            switch (choice) {
                case "1":
                    System.out.println("\n> " + player.attack(enemy));
                    turnCompleted = true;
                    break;

                case "2":
                    if (player.canUseSpecialSkill()) {
                        System.out.println("\n> " + player.useSpecialSkill(enemy));
                        turnCompleted = true;
                    } else {
                        System.out.println("\n[!] MP tidak cukup! Butuh " + Player.SKILL_MP_COST
                                + " MP (MP saat ini: " + player.getMp() + ").");
                    }
                    break;

                case "3":
                    turnCompleted = handleItemMenu();
                    break;

                case "4":
                    player.setDefending(true);
                    System.out.println("\n> " + player.getName()
                            + " memasang kuda-kuda! Damage musuh berikutnya berkurang 50%.");
                    turnCompleted = true;
                    break;

                default:
                    System.out.println("\n[!] Input tidak valid. Pilih angka 1 sampai 4.");
                    break;
            }

            if (!turnCompleted) {
                continue; // Ulangi giliran jika input salah atau batal pakai item
            }

            if (!enemy.isAlive()) {
                return true; // Musuh kalah sebelum sempat membalas
            }

            // Giliran musuh menyerang (Polymorphism)
            System.out.println("> " + enemy.chooseAction(player));

            // Regenerasi MP ringan setiap akhir ronde
            player.setMp(player.getMp() + 5);
        }

        return player.isAlive();
    }

    private boolean handleItemMenu() {
        List<Item> items = player.getInventory();
        System.out.println("\n--- Inventory ---");
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            System.out.printf("[%d] %s (%s +%d) - Sisa: %d%n",
                    i + 1, item.getName(), item.getType(), item.getPower(), item.getQuantity());
        }
        System.out.println("[0] Batal");
        System.out.print("Pilih nomor item: ");

        String input = scanner.nextLine().trim();
        if (input.equals("0")) {
            return false;
        }

        try {
            int index = Integer.parseInt(input) - 1;
            String result = player.useItem(index);
            if (result != null) {
                System.out.println("\n> " + result);
                return true;
            } else {
                System.out.println("\n[!] Item tidak valid atau stok sudah habis.");
                return false;
            }
        } catch (NumberFormatException e) {
            System.out.println("\n[!] Masukkan angka yang valid.");
            return false;
        }
    }
}