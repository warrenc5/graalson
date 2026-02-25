package au.com.devnull.graalson;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonPatch;
import jakarta.json.JsonStructure;
import jakarta.json.JsonValue;
import jakarta.json.spi.JsonProvider;
import java.io.InputStream;
import java.util.Arrays;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

public class GraalsonPointerTest {

    @Test
    public void testAddOperationOnJsonObject() {
        JsonObject target = Json.createObjectBuilder().add("name", "John").add("age", 30).build();

        JsonPatch patch = JsonProvider.provider().createPatchBuilder().add("/city", "Sydney").build();
        JsonObject updated = patch.apply(target);
        assertNotNull(updated);
        assertEquals("John", updated.getString("name"));
        assertEquals(30, updated.getInt("age"));
        assertEquals("Sydney", updated.getString("city"));
    }

    @Test
    public void testAddOperationOnJsonArray() {
        JsonArray target = Json.createArrayBuilder().add("alpha").add("beta").build();

        JsonPatch patch = JsonProvider.provider().createPatchBuilder().add("/1", "gamma").build();

        assertTrue(patch.toJsonArray() instanceof JsonArray);
        assertNotNull(patch.toJsonArray().getFirst());

        JsonArray updated = patch.apply(target);
        assertNotNull(updated);
        System.out.println(Arrays.asList(((GraalsonArray) updated).toArray()).toString());
        assertEquals(3, updated.size());
        assertEquals("alpha", updated.getString(0));
        assertEquals("gamma", updated.getString(1));
        assertEquals("beta", updated.getString(2));
    }

    // ── helpers ──────────────────────────────────────────────────────────

    private JsonStructure readResource(String path) {
        InputStream is = ClassLoader.getSystemClassLoader().getResourceAsStream(path);
        assertNotNull(is, "Resource not found: " + path);
        try (var reader = Json.createReader(is)) {
            return reader.read();
        }
    }

    // ── REPLACE with nested JsonObject ───────────────────────────────────

    @Test
    public void testReplaceWithJsonObject() {
        JsonObject target = Json.createObjectBuilder()
            .add("name", "John")
            .add("address", Json.createObjectBuilder().add("city", "New York").add("state", "NY"))
            .build();

        JsonObject newAddress = Json.createObjectBuilder().add("city", "London").add("country", "UK").build();

        JsonPatch patch = JsonProvider.provider().createPatchBuilder().replace("/address", newAddress).build();

        JsonObject updated = patch.apply(target);
        assertNotNull(updated);
        assertEquals("John", updated.getString("name"));

        JsonObject addr = updated.getJsonObject("address");
        assertNotNull(addr, "address should be present after replace");
        assertEquals("London", addr.getString("city"), "city should be replaced");
        assertEquals("UK", addr.getString("country"), "country should be present");
        assertFalse(addr.containsKey("state"), "state should not be present after whole-object replace");
    }

    @Test
    public void testReplaceWithJsonArray() {
        JsonObject target = Json.createObjectBuilder().add("tags", Json.createArrayBuilder().add("old")).build();

        JsonArray newTags = Json.createArrayBuilder().add("new1").add("new2").build();

        JsonPatch patch = JsonProvider.provider().createPatchBuilder().replace("/tags", newTags).build();

        JsonObject updated = patch.apply(target);
        JsonArray tags = updated.getJsonArray("tags");
        assertNotNull(tags);
        assertEquals(2, tags.size());
        assertEquals("new1", tags.getString(0));
        assertEquals("new2", tags.getString(1));
    }

    // ── ADD with nested JsonObject ───────────────────────────────────────

    @Test
    public void testAddNestedJsonObject() {
        JsonObject target = Json.createObjectBuilder().add("name", "John").build();

        JsonObject address = Json.createObjectBuilder()
            .add("street", "1 Main St")
            .add("city", "Sydney")
            .add("zip", 2000)
            .build();

        JsonPatch patch = JsonProvider.provider().createPatchBuilder().add("/address", address).build();

        JsonObject updated = patch.apply(target);
        assertNotNull(updated);
        assertEquals("John", updated.getString("name"));

        JsonObject addr = updated.getJsonObject("address");
        assertNotNull(addr, "address should be present after add");
        assertEquals("1 Main St", addr.getString("street"));
        assertEquals("Sydney", addr.getString("city"));
        assertEquals(2000, addr.getInt("zip"));
    }

    // ── round-trip with resource files ───────────────────────────────────

    @Test
    public void testDiffApplyRoundTripFromResources() throws JSONException {
        JsonStructure source = readResource("patch/default.json");
        JsonStructure target = readResource("patch/default_1.json");

        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        assertFalse(patch.toJsonArray().isEmpty(), "diff should produce at least one operation");

        JsonStructure result = patch.apply(source);
        JSONAssert.assertEquals(target.toString(), result.toString(), JSONCompareMode.LENIENT);
    }

    @Test
    public void testApplyResourcePatch() throws JSONException {
        JsonStructure source = readResource("patch/default.json");
        JsonArray patchArray = (JsonArray) readResource("patch/patch_diff.json");

        GraalsonPatch patch = new GraalsonPatch(patchArray);
        JsonStructure result = patch.apply(source);

        JSONAssert.assertEquals(
            readResource("patch/default_1.json").toString(),
            result.toString(),
            JSONCompareMode.LENIENT
        );
    }

    // ── verify put round-trips through polyglot ──────────────────────────

    @Test
    public void testPutJsonObjectValueReadBack() {
        JsonObject obj = Json.createObjectBuilder().add("name", "test").build();

        JsonObject nested = Json.createObjectBuilder().add("a", 1).add("b", "two").build();

        // put a JsonObject and read it back
        obj.put("nested", nested);

        JsonValue readBack = obj.get("nested");
        assertNotNull(readBack, "nested should be readable after put");
        assertEquals(
            JsonValue.ValueType.OBJECT,
            readBack.getValueType(),
            "nested should still be an OBJECT, not " + readBack.getValueType()
        );

        JsonObject readBackObj = obj.getJsonObject("nested");
        assertNotNull(readBackObj);
        assertEquals(1, readBackObj.getInt("a"));
        assertEquals("two", readBackObj.getString("b"));
    }
}
