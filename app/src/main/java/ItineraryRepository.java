package com.example.discovertunisia;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Stores an ordered itinerary separately for each signed-in local account. */
final class ItineraryRepository {
    private static final String PREFERENCES = "MyItinerary";
    private static final String KEY_IDS = "itinerary";
    private static final String KEY_ORDER = "itinerary_order";

    private ItineraryRepository() { }

    static List<String> getIds(Context context) {
        SharedPreferences prefs = preferences(context);
        Set<String> saved = prefs.getStringSet(KEY_IDS, new HashSet<>());
        Set<String> ids = new HashSet<>(saved == null ? new HashSet<>() : saved);
        List<String> ordered = decode(prefs.getString(KEY_ORDER, ""));
        List<String> result = new ArrayList<>();
        for (String id : ordered) {
            if (ids.contains(id) && !result.contains(id)) result.add(id);
        }
        List<String> leftovers = new ArrayList<>(ids);
        Collections.sort(leftovers);
        for (String id : leftovers) if (!result.contains(id)) result.add(id);
        return result;
    }

    static boolean add(Context context, String destinationId) {
        if (destinationId == null || destinationId.trim().isEmpty()) return false;
        List<String> ids = getIds(context);
        if (ids.contains(destinationId)) return false;
        ids.add(destinationId);
        save(context, ids);
        return true;
    }

    static boolean remove(Context context, String destinationId) {
        List<String> ids = getIds(context);
        if (!ids.remove(destinationId)) return false;
        save(context, ids);
        return true;
    }

    static boolean moveUp(Context context, String destinationId) {
        List<String> ids = getIds(context);
        int index = ids.indexOf(destinationId);
        if (index <= 0) return false;
        Collections.swap(ids, index, index - 1);
        save(context, ids);
        return true;
    }

    static boolean moveDown(Context context, String destinationId) {
        List<String> ids = getIds(context);
        int index = ids.indexOf(destinationId);
        if (index < 0 || index >= ids.size() - 1) return false;
        Collections.swap(ids, index, index + 1);
        save(context, ids);
        return true;
    }

    private static void save(Context context, List<String> ids) {
        preferences(context).edit()
                .putStringSet(KEY_IDS, new HashSet<>(ids))
                .putString(KEY_ORDER, encode(ids))
                .apply();
    }

    private static List<String> decode(String value) {
        List<String> ids = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) return ids;
        for (String id : value.split(",")) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty() && !ids.contains(trimmed)) ids.add(trimmed);
        }
        return ids;
    }

    private static String encode(List<String> ids) {
        StringBuilder result = new StringBuilder();
        for (String id : ids) {
            if (result.length() > 0) result.append(',');
            result.append(id);
        }
        return result.toString();
    }

    private static SharedPreferences preferences(Context context) {
        return LocalAccountStore.getAccountPreferences(context, PREFERENCES);
    }
}