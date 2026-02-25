package au.com.devnull.graalson;

import jakarta.json.Json;
import jakarta.json.JsonMergePatch;
import jakarta.json.JsonObject;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

/**
 *
 * @author wozza
 */
public class GraalsonMergePatchTest {

    @Test
    public void testMergeDiff() throws JSONException {
        String orig = "merge/merge_orig.json";
        String patch = "merge/merge_patch.json";
        String result = "merge/merge_result.json";

        JsonObject jOrig = Json.createReader(ClassLoader.getSystemResourceAsStream(orig)).readObject();
        JsonObject jPatch = Json.createReader(ClassLoader.getSystemResourceAsStream(patch)).readObject();
        JsonObject jResult = Json.createReader(ClassLoader.getSystemResourceAsStream(result)).readObject();
        JsonMergePatch mPatch = Json.createMergePatch(jPatch);
        JsonMergePatch mDiff = Json.createMergeDiff(jOrig, jResult);
        JSONAssert.assertEquals(mPatch.toString(), mDiff.toString(), JSONCompareMode.STRICT_ORDER);
    }

    @Test
    public void testMergePatchApply() throws JSONException {
        String orig = "merge/merge_orig.json";
        String patch = "merge/merge_patch.json";
        String result = "merge/merge_result.json";

        JsonObject jOrig = Json.createReader(ClassLoader.getSystemResourceAsStream(orig)).readObject();
        JsonObject jPatch = Json.createReader(ClassLoader.getSystemResourceAsStream(patch)).readObject();
        JsonObject jResult = Json.createReader(ClassLoader.getSystemResourceAsStream(result)).readObject();
        JsonMergePatch mPatch = Json.createMergePatch(jPatch);
        JSONAssert.assertEquals(jResult.toString(), mPatch.apply(jOrig).toString(), JSONCompareMode.STRICT_ORDER);
    }
}
