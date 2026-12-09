package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.exception.InvalidRequestException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Small helpers shared by the mappers. */
final class MappingUtils {

    private MappingUtils() {
    }

    /** Trims a value; blank becomes null. */
    static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** Returns the trimmed value, or throws 400 if it is null/blank. */
    static String required(String value, String field) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw new InvalidRequestException("'" + field + "' is required and must not be blank");
        }
        return trimmed;
    }

    /** Trims entries, drops blanks and duplicates (case-insensitive), keeps order. null -> []. */
    static List<String> cleanList(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }
        Set<String> seen = new LinkedHashSet<>();
        for (String value : values) {
            String trimmed = trimToNull(value);
            if (trimmed != null && seen.add(trimmed.toLowerCase())) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
