package com.musicschool.util;

import com.musicschool.exception.DataException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Tiny file-based storage. Each table is one text file in the "data" folder;
 * each record is one line with fields separated by TAB characters.
 */
public final class FileDb {
    private static final Path DIR = Paths.get(System.getProperty("mscss.data", "data"));

    private FileDb() { }

    public static List<String[]> read(String table) throws DataException {
        Path file = DIR.resolve(table + ".txt");
        List<String[]> rows = new ArrayList<>();
        if (!Files.exists(file)) return rows;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isEmpty()) continue;
                String[] parts = line.split("\t", -1);
                for (int i = 0; i < parts.length; i++) parts[i] = unescape(parts[i]);
                rows.add(parts);
            }
        } catch (IOException e) {
            throw new DataException("Cannot read " + file + ": " + e.getMessage(), e);
        }
        return rows;
    }

    public static void write(String table, List<String[]> rows) throws DataException {
        List<String> lines = new ArrayList<>();
        for (String[] row : rows) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < row.length; i++) {
                if (i > 0) sb.append('\t');
                sb.append(escape(row[i]));
            }
            lines.add(sb.toString());
        }
        try {
            Files.createDirectories(DIR);
            Files.write(DIR.resolve(table + ".txt"), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataException("Cannot save " + table + ": " + e.getMessage(), e);
        }
    }

    /** Next free id = highest existing id (first column) + 1. */
    public static int nextId(List<String[]> rows) {
        int max = 0;
        for (String[] r : rows) max = Math.max(max, Integer.parseInt(r[0]));
        return max + 1;
    }

    /** Creates a few starter instruments and rooms the first time the app runs. */
    public static void seedIfNew() throws DataException {
        if (Files.exists(DIR.resolve("instrument.txt"))) return;
        List<String[]> ins = new ArrayList<>();
        String[] names = {"Piano", "Guitar", "Violin", "Drums", "Vocals"};
        for (int i = 0; i < names.length; i++) ins.add(new String[]{String.valueOf(i + 1), names[i]});
        write("instrument", ins);
        List<String[]> rooms = new ArrayList<>();
        rooms.add(new String[]{"1", "Room A", "4"});
        rooms.add(new String[]{"2", "Room B", "6"});
        rooms.add(new String[]{"3", "Hall", "20"});
        write("room", rooms);
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                sb.append(n == 't' ? '\t' : n == 'n' ? '\n' : n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
