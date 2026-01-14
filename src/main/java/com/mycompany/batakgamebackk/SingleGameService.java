package com.mycompany.batakgamebackk;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SingleGameService {
    private static final SingleGameService INSTANCE = new SingleGameService();
    public static SingleGameService getInstance() { return INSTANCE; }

    private final Object lock = new Object();

    // seat: 1..3
    private final String[] seatPlayerId = new String[4]; // index 1..3 kullanacağız
    private final Map<String, Integer> playerSeat = new ConcurrentHashMap<>();
    private final Map<String, String> playerName = new ConcurrentHashMap<>();
    private final Map<String, List<Card>> hands = new ConcurrentHashMap<>();

    private final List<Card> buried = new ArrayList<>();
    private Phase phase = Phase.WAITING;

    private SingleGameService() {}

    public Map<String, Object> joinOrGetSeat(String requestedPlayerId, String name) {
        synchronized (lock) {
            String pid = (requestedPlayerId == null || requestedPlayerId.isBlank())
                    ? UUID.randomUUID().toString()
                    : requestedPlayerId.trim();

            // Eğer zaten kayıtlıysa aynı seat'i döndür
            if (playerSeat.containsKey(pid)) {
                int seat = playerSeat.get(pid);
                playerName.put(pid, safeName(name, "Player " + seat));
                return joinResponse(pid, seat);
            }

            int seat = firstEmptySeat();
            if (seat == -1) {
                throw new IllegalStateException("Masa dolu (3/3).");
            }

            seatPlayerId[seat] = pid;
            playerSeat.put(pid, seat);
            playerName.put(pid, safeName(name, "Player " + seat));

            updatePhase();
            return joinResponse(pid, seat);
        }
    }

    private Map<String, Object> joinResponse(String pid, int seat) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("playerId", pid);
        out.put("seat", seat);
        out.put("phase", phase);
        out.put("players", playersPublic());
        return out;
    }

    private String safeName(String n, String fallback) {
        if (n == null) return fallback;
        String t = n.trim();
        return t.isEmpty() ? fallback : t;
    }

    private int firstEmptySeat() {
        for (int s = 1; s <= 3; s++) if (seatPlayerId[s] == null) return s;
        return -1;
    }

    private void updatePhase() {
        int count = 0;
        for (int s = 1; s <= 3; s++) if (seatPlayerId[s] != null) count++;
        if (phase != Phase.PLAYING) {
            phase = (count == 3) ? Phase.READY : Phase.WAITING;
        }
    }

    public Map<String, Object> start(String playerId) {
        synchronized (lock) {
            if (phase == Phase.PLAYING) throw new IllegalStateException("Oyun zaten başladı.");
            if (phase != Phase.READY) throw new IllegalStateException("3 oyuncu gelmeden başlayamaz.");

            Dealer dealer = new Dealer();
            dealer.dealCards();

            // seat'e göre elleri bağla
            String p1 = seatPlayerId[1];
            String p2 = seatPlayerId[2];
            String p3 = seatPlayerId[3];

            hands.put(p1, new ArrayList<>(dealer.getPlayer1Hand()));
            hands.put(p2, new ArrayList<>(dealer.getPlayer2Hand()));
            hands.put(p3, new ArrayList<>(dealer.getPlayer3Hand()));

            buried.clear();
            buried.addAll(dealer.getBuriedCards());

            phase = Phase.PLAYING;

            // Başlatan kişiye state dönelim
            return stateFor(playerId);
        }
    }

    public Map<String, Object> stateFor(String playerId) {
        synchronized (lock) {
            Integer seat = playerSeat.get(playerId);
            if (seat == null) throw new IllegalArgumentException("Bu tarayıcı oyuna katılmamış. Önce /join çağır.");

            Map<String, Object> dto = new LinkedHashMap<>();
            dto.put("phase", phase);
            dto.put("yourSeat", seat);
            dto.put("yourName", playerName.get(playerId));

            // Sadece kendi elini dön
            dto.put("yourHand", hands.getOrDefault(playerId, List.of()));

            // Diğerlerini sadece public bilgi olarak dön
            dto.put("players", playersPublic());

            // Gömü kartlarını göstermiyoruz; sadece sayısını dön
            dto.put("buriedCount", buried.size());

            return dto;
        }
    }

    private List<Map<String, Object>> playersPublic() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int s = 1; s <= 3; s++) {
            String pid = seatPlayerId[s];
            if (pid == null) continue;
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("seat", s);
            p.put("name", playerName.get(pid));
            p.put("handSize", hands.getOrDefault(pid, List.of()).size());
            list.add(p);
        }
        return list;
    }

    // İstersen “çıkış” endpoint'i için (opsiyonel)
    public void leave(String playerId) {
        synchronized (lock) {
            Integer seat = playerSeat.remove(playerId);
            if (seat != null) {
                seatPlayerId[seat] = null;
                playerName.remove(playerId);
                hands.remove(playerId);
            }
            if (phase != Phase.PLAYING) updatePhase();
        }
    }
}
