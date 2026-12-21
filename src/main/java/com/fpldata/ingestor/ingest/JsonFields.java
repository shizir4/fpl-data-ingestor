package com.fpldata.ingestor.ingest;

import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class JsonFields {

    private JsonFields() {
    }

    public static <T> List<T> mapArray(JsonNode array, Function<JsonNode, T> mapper) {
        List<T> result = new ArrayList<>();
        if (array != null && !array.isNull()) {
            for (JsonNode node : array) {
                result.add(mapper.apply(node));
            }
        }
        return result;
    }

    //"an Integer or null, never a primitive and never an exception"
    public static Integer integer(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asInt();
    }

    public static Long longValue(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asLong();
    }

    public static BigDecimal decimal(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : new BigDecimal(value.asString());
    }

    public static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asString();
    }

    public static boolean bool(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null && value.asBoolean();
    }

    public static OffsetDateTime time(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : OffsetDateTime.parse(value.asString());
    }

    public static LocalDate date(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : LocalDate.parse(value.asString());
    }

    public static int intOrZero(JsonNode node, String field) {
        Integer value = integer(node, field);
        return value == null ? 0 : value;
    }

    public static long longOrZero(JsonNode node, String field) {
        Long value = longValue(node, field);
        return value == null ? 0L : value;
    }
}
