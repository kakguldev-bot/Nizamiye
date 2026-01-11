package me.kerem158.Nizamiye;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class Nizamiye extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    private static final Pattern URL_PATERN = Pattern.compile(
            "((http:\\/\\/|https:\\/\\/)(www\\.)?|[a-zA-Z0-9\\-]+\\.)[a-zA-Z0-9\\-]+\\.[a-z]{2,4}(\\/\\S*)?",
            Pattern.CASE_INSENSITIVE);

    @Override
    public void onEnable() {
        // 1. Altyapı: Config Dosyasını Hazırla
        saveDefaultConfig();
        
        // 2. Altyapı: Komut ve Dinleyicileri Kaydet
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("nizamiye") != null) {
            getCommand("nizamiye").setExecutor(this);
            getCommand("nizamiye").setTabCompleter(this);
        }

        logMesaj("&4Nizamiye &7sistemi ve altyapısı başarıyla kuruldu.");
    }

    // --- KOMUT YÖNETİMİ ---
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String prefix = getConfig().getString("mesajlar.prefix", "&8[&4Nizamiye&8] &7");

        if (args.length > 0 && args[0].equalsIgnoreCase("yenile")) {
            if (!sender.hasPermission("nizamiye.admin")) {
                sender.sendMessage(renklendir(prefix + getConfig().getString("mesajlar.yetki-yok")));
                return true;
            }
            reloadConfig();
            sender.sendMessage(renklendir(prefix + getConfig().getString("mesajlar.yenilendi")));
            return true;
        }

        sender.sendMessage(renklendir(prefix + "&fNizamiye v" + getDescription().getVersion() + " &7- Altyapı Aktif."));
        sender.sendMessage(renklendir(prefix + "&7Kullanım: &f/nizamiye yenile"));
        return true;
    }

    // --- ALTYAPI: OTOMATİK TAMAMLAMA (Tab Complete) ---
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> secenekler = new ArrayList<>();
            secenekler.add("yenile");
            
            // Oyuncunun yazdığı harflere göre listeyi filtrele
            return secenekler.stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    // --- OLAY DİNLEYİCİLERİ ---
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        String player = event.getPlayer().getName();
        String prefix = getConfig().getString("mesajlar.prefix", "&8[&4Nizamiye&8] &7");

        if (getConfig().getBoolean("ayarlar.giris-mesajlarini-temizle")) {
            event.setJoinMessage(null);
            String broadcastMsg = getConfig().getString("mesajlar.giris-mesajı", "").replace("%player%", player);
            Bukkit.broadcastMessage(renklendir(prefix + broadcastMsg));
        }

        if (getConfig().getBoolean("ayarlar.ozel-hosgeldin-mesajı-aktif")) {
            String welcomeMsg = getConfig().getString("mesajlar.hosgeldin-mesajı", "").replace("%player%", player);
            event.getPlayer().sendMessage(renklendir(prefix + welcomeMsg));
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        if (event.getPlayer().hasPermission("nizamiye.bypass")) return;

        String mesaj = event.getMessage();
        String prefix = getConfig().getString("mesajlar.prefix", "&8[&4Nizamiye&8] &7");

        if (getConfig().getBoolean("ayarlar.link-koruması-aktif") && URL_PATERN.matcher(mesaj).find()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(renklendir(prefix + getConfig().getString("mesajlar.link-yasak")));
            return;
        }

        if (getConfig().getBoolean("ayarlar.sohbet-koruması-aktif")) {
            List<String> yasakliKelimeler = getConfig().getStringList("yasakli-kelimeler");
            for (String kelime : yasakliKelimeler) {
                if (mesaj.toLowerCase().contains(kelime.toLowerCase())) {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(renklendir(prefix + getConfig().getString("mesajlar.sohbet-uyari")));
                    return;
                }
            }
        }
    }

    // --- YARDIMCI METODLAR (ALTYAPI) ---
    private String renklendir(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private void logMesaj(String mesaj) {
        getServer().getConsoleSender().sendMessage(renklendir("&8[&4Nizamiye-Sistem&8] " + mesaj));
    }

    @Override
    public void onDisable() {
        logMesaj("&cEmniyet sistemleri kapatıldı, nizam askıya alındı.");
    }
}