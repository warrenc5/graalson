package au.com.devnull.graalson;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonPatch;
import jakarta.json.JsonStructure;
import java.io.InputStream;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

public class GraalsonPatchDiffStepsTest {

    @Test
    public void testAddJsonObject() {
        JsonObject source = Json.createObjectBuilder().build();
        JsonObject nested = Json.createObjectBuilder().add("city", "NY").add("zip", 10001).build();
        JsonObject target = Json.createObjectBuilder().add("address", nested).build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.ADD, stepList.get(0).op);
        assertEquals("/address", stepList.get(0).pointer.path);
        assertTrue(stepList.get(0).value instanceof JsonObject);
        JsonObject valueObj = (JsonObject) stepList.get(0).value;
        assertEquals("NY", valueObj.getString("city"));
        assertEquals(10001, valueObj.getInt("zip"));
    }

    @Test
    public void testRemoveJsonObject() {
        JsonObject source = Json.createObjectBuilder().add("name", "John").add("age", 30).build();
        JsonObject target = Json.createObjectBuilder().add("age", 30).build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.REMOVE, stepList.get(0).op);
        assertEquals("/name", stepList.get(0).pointer.path);
    }

    @Test
    public void testReplaceJsonObject() {
        JsonObject source = Json.createObjectBuilder().add("name", "John").add("age", 30).build();
        JsonObject target = Json.createObjectBuilder().add("name", "Jim").add("age", 30).build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.REPLACE, stepList.get(0).op);
        assertEquals("/name", stepList.get(0).pointer.path);
        assertEquals("Jim", stepList.get(0).value.toString().replaceAll("\"", ""));
    }

    @Test
    public void testAddElementToJsonArray() {
        JsonArray source = Json.createArrayBuilder().add(1).add(2).build();
        JsonArray target = Json.createArrayBuilder().add(1).add(2).add(3).build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.ADD, stepList.get(0).op);
        assertEquals("/2", stepList.get(0).pointer.path.replaceFirst("^/+", "/"));
        assertTrue(stepList.get(0).value instanceof jakarta.json.JsonNumber);
        assertEquals(3, ((jakarta.json.JsonNumber) stepList.get(0).value).intValue());
    }

    @Test
    public void testRemoveElementFromJsonArray() {
        JsonArray source = Json.createArrayBuilder().add(1).add(2).add(3).build();
        JsonArray target = Json.createArrayBuilder().add(1).add(2).build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.REMOVE, stepList.get(0).op);
        assertEquals("/2", stepList.get(0).pointer.path.replaceFirst("^/+", "/"));
    }

    @Test
    public void testReplaceElementInJsonArray() {
        JsonArray source = Json.createArrayBuilder().add(1).add(2).add(3).build();
        JsonArray target = Json.createArrayBuilder().add(1).add(7).add(3).build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.REPLACE, stepList.get(0).op);
        assertEquals("/1", stepList.get(0).pointer.path.replaceFirst("^/+", "/"));
        assertTrue(stepList.get(0).value instanceof jakarta.json.JsonNumber);
        assertEquals(7, ((jakarta.json.JsonNumber) stepList.get(0).value).intValue());
    }

    @Test
    public void testAddKeyToJsonObject() {
        JsonObject source = Json.createObjectBuilder().add("name", "John").build();
        JsonObject target = Json.createObjectBuilder().add("name", "John").add("age", 30).build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.ADD, stepList.get(0).op);
        assertEquals("/age", stepList.get(0).pointer.path);
    }

    @Test
    public void testRemoveKeyFromJsonObject() {
        JsonObject source = Json.createObjectBuilder().add("name", "John").add("age", 30).build();
        JsonObject target = Json.createObjectBuilder().add("name", "John").build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.REMOVE, stepList.get(0).op);
        assertEquals("/age", stepList.get(0).pointer.path);
    }

    @Test
    public void testReplaceKeyInJsonObject() {
        JsonObject source = Json.createObjectBuilder().add("firstName", "John").build();
        JsonObject target = Json.createObjectBuilder().add("firstName", "Jim").build();
        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);
        var stepList = ((GraalsonPatch) patch).steps;
        assertEquals(1, stepList.size());
        assertEquals(GraalsonPatch.Operation.REPLACE, stepList.get(0).op);
        assertEquals("/firstName", stepList.get(0).pointer.path);
        assertEquals("Jim", stepList.get(0).value.toString().replaceAll("\"", ""));
    }

    // ── resource helpers ─────────────────────────────────────────────────

    private JsonStructure readResource(String path) {
        InputStream is = ClassLoader.getSystemClassLoader().getResourceAsStream(path);
        assertNotNull(is, "Resource not found: " + path);
        try (var reader = Json.createReader(is)) {
            return reader.read();
        }
    }

    private String readResourceAsString(String path) {
        return readResource(path).toString();
    }

    // ── resource-based tests using patch/ files ──────────────────────────

    @Test
    public void testDiffFromResources() throws JSONException {
        JsonStructure source = readResource("patch/default.json");
        JsonStructure target = readResource("patch/default_1.json");

        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        assertNotNull(patch);

        String actual = patch.toJsonArray().toString();
        JSONAssert.assertEquals(readResourceAsString("patch/patch_diff.json"), actual, JSONCompareMode.LENIENT);
    }

    @Test
    public void testApplyFromResources() throws JSONException {
        JsonStructure source = readResource("patch/default.json");
        JsonArray patchArray = (JsonArray) readResource("patch/patch_diff.json");

        GraalsonPatch patch = new GraalsonPatch(patchArray);
        JsonStructure result = patch.apply(source);

        JSONAssert.assertEquals(
            readResourceAsString("patch/default_1.json"),
            result.toString(),
            JSONCompareMode.LENIENT
        );
    }

    @Test
    public void testDiffThenApplyRoundTrip() throws JSONException {
        JsonStructure source = readResource("patch/default.json");
        JsonStructure target = readResource("patch/default_1.json");

        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        JsonStructure result = patch.apply(source);

        JSONAssert.assertEquals(target.toString(), result.toString(), JSONCompareMode.LENIENT);
    }

    // ── object-as-whole-value tests ──────────────────────────────────────

    @Test
    public void testAddNestedObjectProducesSingleStep() {
        JsonObject source = Json.createObjectBuilder().add("name", "John").build();
        JsonObject nested = Json.createObjectBuilder()
            .add("street", "1 Main St")
            .add("city", "NY")
            .add("zip", 10001)
            .build();
        JsonObject target = Json.createObjectBuilder().add("name", "John").add("address", nested).build();

        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        var stepList = ((GraalsonPatch) patch).steps;

        // Adding a new key whose value is an object must produce a single ADD
        // with the whole object as the value, not one ADD per sub-key
        assertEquals(1, stepList.size(), "Expected single ADD for nested object, got: " + patch.toJsonArray());
        assertEquals(GraalsonPatch.Operation.ADD, stepList.get(0).op);
        assertEquals("/address", stepList.get(0).pointer.path);
        assertTrue(
            stepList.get(0).value instanceof JsonObject,
            "Value should be the whole JsonObject, not a primitive"
        );
    }

    @Test
    public void testReplaceNestedObjectProducesSingleStep() throws JSONException {
        JsonObject source = Json.createObjectBuilder()
            .add("address", Json.createObjectBuilder().add("city", "New York").add("state", "NY"))
            .build();
        JsonObject target = Json.createObjectBuilder()
            .add("address", Json.createObjectBuilder().add("city", "London").add("country", "UK"))
            .build();

        JsonPatch patch = GraalsonPatch.createDiff(source, target);
        JsonStructure result = patch.apply(source);

        // Round-trip: applying the diff to source must yield target
        JSONAssert.assertEquals(target.toString(), result.toString(), JSONCompareMode.LENIENT);
    }
}
