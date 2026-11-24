package rage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JsonSave {
    static String SaveFile = "calm_saves.json";

    public static void save(GamePanel gp) {
    	Path path = Paths.get(SaveFile);
    	System.out.println("Versuche zu speichern unter: " + path.toAbsolutePath());
        KeyHandler kh = gp.keyH; 
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"levelAvailable\": ").append(gp.levelAvailable).append(",\n");
        json.append("  \"playTime\": ").append(gp.getPlayTimeMs()).append(",\n");
        json.append("  \"codeUp\": ").append(kh.codeUp).append(",\n");
        json.append("  \"codeDown\": ").append(kh.codeDown).append(",\n");
        json.append("  \"codeLeft\": ").append(kh.codeLeft).append(",\n");
        json.append("  \"codeRight\": ").append(kh.codeRight).append(",\n");
        json.append("  \"codeDash\": ").append(kh.codeDash).append(",\n");
        json.append("  \"codeShot\": ").append(kh.codeShot).append(",\n");
        json.append("  \"codeSword\": ").append(kh.codeSword).append(",\n");
        json.append("  \"codeInteract\": ").append(kh.codeInteract).append("\n");
        json.append("}");

        try {
            path = Paths.get(SaveFile);
            Files.writeString(path, json.toString());
            System.out.println("Gespeichert");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static SaveData load() {
        Path path = Paths.get(SaveFile);
        if (!Files.exists(path)) return null;

        try {
            String content = Files.readString(path);
            SaveData infos = new SaveData();
            infos.levelAvailable = parseIntValue(content, "levelAvailable", 1);
            infos.playTimeMs = parseLongValue(content, "playTime", 0L);

            infos.codeUp = parseIntValue(content, "codeUp", java.awt.event.KeyEvent.VK_W);
            infos.codeDown = parseIntValue(content, "codeDown", java.awt.event.KeyEvent.VK_S);
            infos.codeLeft = parseIntValue(content, "codeLeft", java.awt.event.KeyEvent.VK_A);
            infos.codeRight = parseIntValue(content, "codeRight", java.awt.event.KeyEvent.VK_D);
            infos.codeDash = parseIntValue(content, "codeDash", java.awt.event.KeyEvent.VK_SPACE);
            infos.codeShot = parseIntValue(content, "codeShot", java.awt.event.KeyEvent.VK_K);
            infos.codeSword = parseIntValue(content, "codeSword", java.awt.event.KeyEvent.VK_J);
            infos.codeInteract = parseIntValue(content, "codeInteract", java.awt.event.KeyEvent.VK_I);

            System.out.println("Geladen");
            return infos;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static int parseIntValue(String json, String key, int defaultValue) {
        String val = extractRawValue(json, key);
        if (val == null || val.isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static long parseLongValue(String json, String key, long defaultValue) {
        String val = extractRawValue(json, key);
        if (val == null || val.isEmpty()) return defaultValue;
        try {
            return Long.parseLong(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static String extractRawValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;

        int colonIndex = json.indexOf(":", keyIndex + searchKey.length());
        if (colonIndex == -1) return null;

        int start = colonIndex + 1;
        int endComma = json.indexOf(",", start);
        int endBrace = json.indexOf("}", start);

        int end;
        if (endComma != -1 && endBrace != -1) {
            end = Math.min(endComma, endBrace);
        } else if (endComma != -1) {
            end = endComma;
        } else {
            end = endBrace;
        }
        if (end == -1) return null;

        return json.substring(start, end).trim();
    }
}