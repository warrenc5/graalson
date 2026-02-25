package au.com.devnull.graalson;

import jakarta.json.Json;
import jakarta.json.JsonMergePatch;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;

/**
 * roughly implements RFC7369 JSON Merge Patch
 * http://tools.ietf.org/html/rfc7396
 *
 * @author wozza
 */
public final class GraalsonMergePatch implements JsonMergePatch {

    JsonValue value = null;

    public GraalsonMergePatch(JsonValue mergePatch) {
        this.value = mergePatch;
    }

    @Override
    public JsonValue apply(JsonValue target) {
        if (value == null || value.getValueType() != JsonValue.ValueType.OBJECT) {
            return value;
        }

        JsonObject patch = value.asJsonObject();

        JsonObject targetObj = (target != null && target.getValueType() == JsonValue.ValueType.OBJECT)
            ? target.asJsonObject()
            : Json.createObjectBuilder().build();

        JsonObjectBuilder builder = Json.createObjectBuilder();

        // Copy existing target keys, applying patch modifications
        for (String key : targetObj.keySet()) {
            if (patch.containsKey(key)) {
                JsonValue patchVal = patch.get(key);
                if (patchVal.getValueType() == JsonValue.ValueType.NULL) {
                    // null means remove – skip this key
                    continue;
                }
                if (
                    patchVal.getValueType() == JsonValue.ValueType.OBJECT &&
                    targetObj.get(key).getValueType() == JsonValue.ValueType.OBJECT
                ) {
                    // Both are objects – recurse
                    GraalsonMergePatch nested = new GraalsonMergePatch(patchVal);
                    builder.add(key, nested.apply(targetObj.get(key)));
                } else {
                    // Replace with patch value
                    builder.add(key, patchVal);
                }
            } else {
                // Key not mentioned in patch – keep original
                builder.add(key, targetObj.get(key));
            }
        }

        // Add new keys from patch that are not in target
        for (String key : patch.keySet()) {
            if (!targetObj.containsKey(key)) {
                JsonValue patchVal = patch.get(key);
                if (patchVal.getValueType() != JsonValue.ValueType.NULL) {
                    builder.add(key, patchVal);
                }
            }
        }

        return builder.build();
    }

    @Override
    public JsonValue toJsonValue() {
        return value;
    }

    public String toString() {
        if (value == null) {
            return null;
        }
        return value.toString();
    }

    /**
     * Computes an RFC 7396 merge patch that transforms {@code src} into {@code dest}.
     *
     * <ul>
     *   <li>Keys present in both with equal values are omitted from the patch.</li>
     *   <li>Keys present in both whose values are both objects are diffed recursively.</li>
     *   <li>Keys present in both with different (non-object) values produce the dest value.</li>
     *   <li>Keys only in dest are added with the dest value.</li>
     *   <li>Keys only in src are set to {@code null} (meaning "remove").</li>
     * </ul>
     */
    public static JsonStructure createMergePatchDiff(JsonObject src, JsonObject dest) {
        JsonObjectBuilder builder = Json.createObjectBuilder();

        // Walk dest keys – additions and changes
        for (String key : dest.keySet()) {
            JsonValue destVal = dest.get(key);
            JsonValue srcVal = src.get(key);

            if (srcVal == null) {
                // Key added in dest
                builder.add(key, destVal);
            } else if (
                srcVal.getValueType() == JsonValue.ValueType.OBJECT &&
                destVal.getValueType() == JsonValue.ValueType.OBJECT
            ) {
                // Both objects – recurse
                JsonObject nested = (JsonObject) createMergePatchDiff(srcVal.asJsonObject(), destVal.asJsonObject());
                if (!nested.isEmpty()) {
                    builder.add(key, nested);
                }
            } else if (!srcVal.equals(destVal)) {
                // Value changed
                builder.add(key, destVal);
            }
        }

        // Walk src keys – removals
        for (String key : src.keySet()) {
            if (!dest.containsKey(key)) {
                builder.addNull(key);
            }
        }

        return builder.build();
    }
}
