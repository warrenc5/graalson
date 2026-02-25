package au.com.devnull.graalson;

import static au.com.devnull.graalson.GraalsonStructure.valueFor;
import static au.com.devnull.graalson.GraalsonValue.toValue;
import static jakarta.json.JsonValue.ValueType.ARRAY;
import static jakarta.json.JsonValue.ValueType.FALSE;
import static jakarta.json.JsonValue.ValueType.NULL;
import static jakarta.json.JsonValue.ValueType.NUMBER;
import static jakarta.json.JsonValue.ValueType.OBJECT;
import static jakarta.json.JsonValue.ValueType.STRING;
import static jakarta.json.JsonValue.ValueType.TRUE;

import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import org.graalvm.polyglot.Value;

/**
 *
 * @author wozza
 */
public class GraalsonObjectBuilder implements JsonObjectBuilder {

    Value value = null;

    public GraalsonObjectBuilder() {
        this.value = valueFor(Map.class);
    }

    GraalsonObjectBuilder(Map<String, ?> map) {
        this();
        map.forEach((k, v) -> {
            if (v instanceof JsonValue jv) {
                add(k, jv);
            } else {
                value.putMember(k, v);
            }
        });
    }

    GraalsonObjectBuilder(JsonObject obj) {
        this.value = toValue(obj);
    }

    @Override
    public JsonObjectBuilder add(String name, JsonValue value) {
        switch (value.getValueType()) {
            case ARRAY:
                this.value.putMember(name, toValue(value));
                break;
            case OBJECT:
                this.value.putMember(name, toValue(value));
                break;
            case STRING:
                this.value.putMember(name, ((jakarta.json.JsonString) value).getString());
                break;
            case NUMBER:
                this.value.putMember(name, ((jakarta.json.JsonNumber) value).numberValue());
                break;
            case TRUE:
                this.value.putMember(name, true);
                break;
            case FALSE:
                this.value.putMember(name, false);
                break;
            case NULL:
                this.value.putMember(name, (Object) null);
                break;
        }
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, String value) {
        this.value.putMember(name, value);
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, BigInteger value) {
        this.value.putMember(name, value);
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, BigDecimal value) {
        this.value.putMember(name, value);
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, int value) {
        this.value.putMember(name, value);
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, long value) {
        this.value.putMember(name, value);
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, double value) {
        this.value.putMember(name, value);
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, boolean value) {
        this.value.putMember(name, value);
        return this;
    }

    @Override
    public JsonObjectBuilder addNull(String name) {
        this.value.putMember(name, (Object) null);
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, JsonObjectBuilder builder) {
        //TODO: evaluate build later?
        this.value.putMember(name, builder.build());
        return this;
    }

    @Override
    public JsonObjectBuilder add(String name, JsonArrayBuilder builder) {
        //TODO: evaluate build later?
        this.value.putMember(name, builder.build());
        return this;
    }

    @Override
    public JsonObject build() {
        GraalsonObject o = new GraalsonObject(value);
        return o;
    }

    //Extra implementation for json-path
    public GraalsonObjectBuilder remove(String toString) {
        return this;
    }
}
