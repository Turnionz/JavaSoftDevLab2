package ua.kpi.comsys.collections;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogAnalyzer {

    private static final Pattern COMMON_LOG_PATTERN = Pattern.compile(
            "^(\\S+)\\s+\\S+\\s+\\S+\\s+"
                    + "\\[\\d{2}/[A-Za-z]{3}/\\d{4}:\\d{2}:\\d{2}:\\d{2}\\s+[+-]\\d{4}\\]\\s+"
                    + "\"(?:[^\"\\\\]|\\\\.)+\"\\s+"
                    + "\\d{3}\\s+"
                    + "(?:\\d+|-)$"
    );

    public Set<String> getUniqueIps(List<String> logLines) {
        if (logLines == null) {
            throw new IllegalArgumentException("logLines cannot be null");
        }

        Set<String> uniqueIps = new LinkedHashSet<>();
        for (String line : logLines) {
            String ip = extractValidIp(line);
            if (ip != null) {
                uniqueIps.add(ip);
            }
        }
        return uniqueIps;
    }

    public List<String> getTopIps(List<String> logLines, int topN) {
        if (logLines == null) {
            throw new IllegalArgumentException("logLines cannot be null");
        }
        if (topN <= 0) {
            throw new IllegalArgumentException("topN must be greater than 0");
        }

        Map<String, Long> frequencyByIp = new HashMap<>();
        for (String line : logLines) {
            String ip = extractValidIp(line);
            if (ip != null) {
                frequencyByIp.merge(ip, 1L, Long::sum);
            }
        }

        return frequencyByIp.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(topN)
                .map(Map.Entry::getKey)
                .toList();
    }

    private String extractValidIp(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }
        Matcher matcher = COMMON_LOG_PATTERN.matcher(line.trim());
        if (!matcher.matches()) {
            return null;
        }
        String candidateIp = matcher.group(1);
        return isValidIpAddress(candidateIp) ? candidateIp : null;
    }

    private boolean isValidIpAddress(String ip) {
        return isValidIpv4(ip) || isValidIpv6(ip);
    }

    private boolean isValidIpv4(String ip) {
        String[] parts = ip.split("\\.", -1);
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3) {
                return false;
            }
            for (int i = 0; i < part.length(); i++) {
                if (!Character.isDigit(part.charAt(i))) {
                    return false;
                }
            }
            int octet = Integer.parseInt(part);
            if (octet < 0 || octet > 255) {
                return false;
            }
        }
        return true;
    }

    private boolean isValidIpv6(String ip) {
        if (!ip.contains(":") || ip.contains(":::")) {
            return false;
        }
        String[] doubleColonSplit = ip.split("::", -1);
        if (doubleColonSplit.length > 2) {
            return false;
        }
        int totalGroups = 0;
        for (String segment : doubleColonSplit) {
            if (segment.isEmpty()) {
                continue;
            }
            String[] groups = segment.split(":", -1);
            for (String group : groups) {
                if (group.isEmpty() || group.length() > 4) {
                    return false;
                }
                for (int i = 0; i < group.length(); i++) {
                    char ch = group.charAt(i);
                    boolean isHex = (ch >= '0' && ch <= '9')
                            || (ch >= 'a' && ch <= 'f')
                            || (ch >= 'A' && ch <= 'F');
                    if (!isHex) {
                        return false;
                    }
                }
                totalGroups++;
            }
        }
        return doubleColonSplit.length == 2 ? totalGroups < 8 : totalGroups == 8;
    }
}
