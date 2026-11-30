package com.school.menu;

import java.util.HashMap;
import java.util.Map;

/**
 * DTO សម្រាប់បង្ហាញចំនួនទិន្នន័យ (Count Badges) នៅលើ Sidebar Menu
 */
public class MenuCountResponse {

    private Map<String, Long> counts = new HashMap<>();

    public MenuCountResponse() {}

    public MenuCountResponse(Map<String, Long> counts) {
        this.counts = counts;
    }

    public Map<String, Long> getCounts() {
        return counts;
    }

    public void setCounts(Map<String, Long> counts) {
        this.counts = counts;
    }
}
