package org.nonprofit.beneficiary.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Puts a record back in its old place when an action is undone or redone.
 * IDs such as BEN-3, NED-12 and DST-7 are handed out in the order records
 * are created, which is also the order they are kept in, so the old place
 * is found by the number after the dash.
 */
final class IdOrder {

    private IdOrder() {
    }

    /** The number after the dash, e.g. 12 for NED-12. */
    static int number(String id) {
        return Integer.parseInt(id.substring(id.indexOf('-') + 1));
    }

    /** Inserts {@code item} before the first item with a higher id number. */
    static <T> void insert(List<T> list, T item, Function<T, String> idOf) {
        int wanted = number(idOf.apply(item));
        int at = list.size();
        for (int i = 0; i < list.size(); i++) {
            if (number(idOf.apply(list.get(i))) > wanted) {
                at = i;
                break;
            }
        }
        list.add(at, item);
    }

    /** Puts an entry in a map that keeps insertion order, at the place its id number belongs. */
    static <V> void put(LinkedHashMap<String, V> map, String id, V value) {
        List<Map.Entry<String, V>> entries = new ArrayList<>(map.entrySet());
        map.clear();
        boolean placed = false;
        for (Map.Entry<String, V> entry : entries) {
            if (!placed && number(entry.getKey()) > number(id)) {
                map.put(id, value);
                placed = true;
            }
            map.put(entry.getKey(), entry.getValue());
        }
        if (!placed) {
            map.put(id, value);
        }
    }
}
