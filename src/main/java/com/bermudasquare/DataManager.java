package com.bermudasquare;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** File-backed storage. Existing pipe-delimited records are deliberately retained. */
public final class DataManager {
    private static final Path ROOT = Paths.get(System.getProperty("bermuda.home", ".")).toAbsolutePath().normalize();
    private static final Path DATA = ROOT.resolve("data");
    public static final Path ACCOUNTS = DATA.resolve("AccDet.txt");
    public static final Path BILLS = DATA.resolve("billDet.txt");
    public static final Path STOCK = DATA.resolve("prodStock.txt");
    public static final Path REQUESTS = DATA.resolve("requests.txt");
    public static final Path EMPLOYEES = DATA.resolve("employees.txt");
    public static final Path PURCHASES = DATA.resolve("purchases.txt");
    public static final Path SALARIES = DATA.resolve("salaries.txt");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private DataManager() {}

    public static void init() throws IOException {
        Files.createDirectories(DATA);
        for (Path p : List.of(ACCOUNTS, BILLS, STOCK, REQUESTS, EMPLOYEES, PURCHASES, SALARIES))
            if (Files.notExists(p)) Files.createFile(p);
        if (read(ACCOUNTS).isEmpty()) {
            append(ACCOUNTS, "admin|admin123|ADMIN");
            append(ACCOUNTS, "worker|worker123|WORKER");
        }
        if (read(STOCK).isEmpty()) {
            append(STOCK, "P001|Rice 5kg|Groceries|20|250|300|5");
            append(STOCK, "P002|Bath Soap|Personal Care|40|25|35|8");
            append(STOCK, "P003|Shampoo|Personal Care|25|80|110|5");
            append(STOCK, "P004|Biscuits|Snacks|50|10|15|10");
        }
    }
    public static List<String> read(Path p) throws IOException {
        if (Files.notExists(p)) return new ArrayList<>();
        return new ArrayList<>(Files.readAllLines(p, StandardCharsets.UTF_8));
    }
    public static void append(Path p, String line) throws IOException {
        Files.createDirectories(p.getParent());
        Files.writeString(p, line + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    public static void overwrite(Path p, List<String> lines) throws IOException {
        Files.write(p, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    public static String now() { return LocalDateTime.now().format(TIME); }
    public static String clean(String s) { return s == null ? "" : s.trim().replace('|', '/').replace('\n', ' ').replace('\r', ' '); }
    public static String[] fields(String line) { return line.split("\\|", -1); }
    public static boolean authenticate(String username, String password, String role) throws IOException {
        for (String l : read(ACCOUNTS)) {
            String[] f = fields(l);
            if (f.length >= 3 && f[0].equals(username) && f[1].equals(password) && f[2].equalsIgnoreCase(role)) {
                if (role.equalsIgnoreCase("WORKER")) {
                    boolean active = false;
                    for (String e : read(EMPLOYEES)) { String[] ef = fields(e); if (ef.length >= 6 && ef[2].equals(username) && ef[5].equalsIgnoreCase("ACTIVE")) active = true; }
                    boolean employeeRecordExists = read(EMPLOYEES).stream().anyMatch(e -> { String[] ef = fields(e); return ef.length >= 4 && ef[2].equals(username); });
                    if (employeeRecordExists && !active) return false;
                }
                return true;
            }
        }
        return false;
    }
    public static List<String[]> products() throws IOException {
        List<String[]> out = new ArrayList<>();
        for (String l : read(STOCK)) { String[] f = fields(l); if (f.length >= 7) out.add(f); }
        return out;
    }
    public static String[] product(String id) throws IOException {
        for (String[] p : products()) if (p[0].equalsIgnoreCase(id)) return p;
        return null;
    }
    public static void changeStock(String id, int delta) throws IOException {
        List<String> rows = read(STOCK); boolean found = false;
        for (int i = 0; i < rows.size(); i++) {
            String[] f = fields(rows.get(i));
            if (f.length >= 7 && f[0].equalsIgnoreCase(id)) {
                int q = Integer.parseInt(f[3]) + delta;
                if (q < 0) throw new IllegalArgumentException("Insufficient stock for " + f[1]);
                f[3] = Integer.toString(q); rows.set(i, String.join("|", f)); found = true; break;
            }
        }
        if (!found) throw new IllegalArgumentException("Product ID not found: " + id);
        overwrite(STOCK, rows);
    }
    public static String nextId(Path path, String prefix) throws IOException {
        int max = 0;
        for (String l : read(path)) { String[] f = fields(l); if (f.length > 0 && f[0].startsWith(prefix)) { try { max = Math.max(max, Integer.parseInt(f[0].substring(prefix.length()))); } catch (NumberFormatException ignored) {} } }
        return prefix + String.format(Locale.ROOT, "%04d", max + 1);
    }
    public static boolean hasUsername(String username) throws IOException {
        for (String l : read(ACCOUNTS)) { String[] f = fields(l); if (f.length >= 1 && f[0].equalsIgnoreCase(username)) return true; } return false;
    }
    public static List<String[]> employees() throws IOException {
        List<String[]> out = new ArrayList<>(); for (String l : read(EMPLOYEES)) { String[] f = fields(l); if (f.length >= 6) out.add(f); } return out;
    }
    public static void addEmployee(String name, String username, String password, String role, double salary) throws IOException {
        if (hasUsername(username)) throw new IllegalArgumentException("That username already exists.");
        String id = nextId(EMPLOYEES, "EMP");
        append(EMPLOYEES, String.join("|", id, clean(name), clean(username), clean(role.toUpperCase(Locale.ROOT)), Double.toString(salary), "ACTIVE"));
        append(ACCOUNTS, String.join("|", clean(username), clean(password), clean(role.toUpperCase(Locale.ROOT))));
    }
    public static void deactivateEmployee(String employeeId) throws IOException {
        List<String> rows = read(EMPLOYEES); String username = null; boolean found = false;
        for (int i = 0; i < rows.size(); i++) { String[] f = fields(rows.get(i)); if (f.length >= 6 && f[0].equalsIgnoreCase(employeeId)) { f[5] = "INACTIVE"; username = f[2]; rows.set(i, String.join("|", f)); found = true; break; } }
        if (!found) throw new IllegalArgumentException("Employee ID not found.");
        overwrite(EMPLOYEES, rows);
        // Account rows remain in the original format; inactive employee check blocks sign-in.
    }
    public static String usernameForEmployee(String id) throws IOException { for (String[] e : employees()) if (e[0].equalsIgnoreCase(id)) return e[2]; return ""; }
    public static String employeeName(String username) throws IOException { for (String[] e : employees()) if (e[2].equalsIgnoreCase(username)) return e[1]; return username; }
}
