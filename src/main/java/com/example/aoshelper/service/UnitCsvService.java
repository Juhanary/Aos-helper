package com.example.aoshelper.service;

import com.example.aoshelper.domain.Unit;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CSV-vientiapuri yksiköiden listalle. Vaatimus 6.9 (CSV-tuonti/vienti) — vienti toteutettu.
 */
@Service
public class UnitCsvService {

    public InputStream toCsv(List<Unit> units) {
        StringBuilder sb = new StringBuilder();
        sb.append("Name;Faction;Alliance;Points;Move;Wounds;Save;Released;Keywords\n");
        for (Unit u : units) {
            sb.append(escape(u.getName())).append(';');
            sb.append(u.getFaction() != null ? escape(u.getFaction().getName()) : "").append(';');
            sb.append(u.getFaction() != null && u.getFaction().getGrandAlliance() != null
                    ? u.getFaction().getGrandAlliance().name() : "").append(';');
            sb.append(u.getPointsCost()).append(';');
            sb.append(u.getMove()).append(';');
            sb.append(u.getWounds()).append(';');
            sb.append(u.getSave()).append(';');
            sb.append(u.getReleaseDate()).append(';');
            sb.append(escape(u.getKeywords().stream()
                    .map(k -> k.getName()).collect(Collectors.joining(",")))).append('\n');
        }
        return new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(";") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
