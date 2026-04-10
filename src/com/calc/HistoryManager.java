package com.calc;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class HistoryManager {

    private static final String FILE_PATH =
            System.getProperty("user.home") + File.separator + "calc_history.dat";

    private final List<HistoryEntry> entries = new ArrayList<>();

    public HistoryManager() {
        load();
    }

    public void add(String expression, String result) {
        entries.add(0, new HistoryEntry(expression, result));
        if (entries.size() > 200) entries.remove(entries.size() - 1);
        save();
    }

    public List<HistoryEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    public void clear() {
        entries.clear();
        save();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<HistoryEntry> loaded = (List<HistoryEntry>) ois.readObject();
            entries.addAll(loaded);
        } catch (Exception ignored) {}
    }

    private void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(entries);
        } catch (IOException ignored) {}
    }
}