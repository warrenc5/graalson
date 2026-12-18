# graalson
Javax.JSON EE bindings for graaljs

Common pattern to access JSON capabilities directly on graal vm.

        JsonProvider provider = JsonProvider.provider();
        URL test = GraalsonTest.class.getResource("/default.json");
        Reader scriptReader = Files.newBufferedReader(Paths.get(test.toURI()));
        JsonReader reader = Json.createReader(scriptReader);
        JsonObject jsonObject = reader.readObject();
        javax.script.Bindings result = (Bindings) new JsonObjectBindings(jsonObject);
        System.out.println(result.toString());

        Writer writer = new OutputStreamWriter(System.out);
        JsonWriter jwriter = Json.createWriter(writer);
        jwriter.write(jsonObject);

## Features

- javax.json / jakarta.json API (`JsonProvider`, `JsonReader`, `JsonWriter`, ...)
  implemented on the GraalVM polyglot Context with the graaljs engine.
- Thread safe: each thread enters its own polyglot Context - a GraalVM Context
  cannot be concurrently entered by multiple threads.
- Lenient parsing: input that is not strict JSON (comments, the legacy
  `config = { }` wrapper) falls back to a JS `eval`, so JS object literals
  parse too.
- `GraalsonValue` adds patch, apply, diff and merge operations on JSON values.

Load from json resource

        {
             "firstName": "John", "lastName": "Smith", "age": 25,
             "address" : {
                 "streetAddress": "21 2nd Street",
                 "city": "New York",
                 "state": "NY",
                 "postalCode": "10021"
             },
             "phoneNumber": [
                 { "type": "home", "number": "212 555-1234" },
                 { "type": "fax", "number": "646 555-4567" }
             ]
        }

Or build from objects

         JsonBuilderFactory factory = Json.createBuilderFactory(config);
         JsonObject value = factory.createObjectBuilder()
             .add("firstName", "John")
             .add("lastName", "Smith")
             .add("age", 25)
             .add("address", factory.createObjectBuilder()
                 .add("streetAddress", "21 2nd Street")
                 .add("city", "New York")
                 .add("state", "NY")
                 .add("postalCode", "10021"))
             .add("phoneNumber", factory.createArrayBuilder()
                 .add(factory.createObjectBuilder()
                     .add("type", "home")
                     .add("number", "212 555-1234"))
                 .add(factory.createObjectBuilder()
                     .add("type", "fax")
                     .add("number", "646 555-4567")))
             .build();

## Add dependency

```
        <dependency>
            <groupId>mobi.mofokom</groupId>
            <artifactId>graalson</artifactId>
            <version>1.0.8-SNAPSHOT</version>
        </dependency>
```

or with jbang

```
        //DEPS mobi.mofokom:graalson:1.0.8-SNAPSHOT
```

## Build

Requires the GraalVM polyglot dependencies (`graal.version` property in the
pom, currently 25) - build and test with a matching JDK.

        mvn install

Library is used by Graalson-trax transformer

https://www.github.com/warrenc5/graalson-trax

```
        <dependency>
            <groupId>mobi.mofokom</groupId>
            <artifactId>graalson-trax</artifactId>
            <version>1.0.5-SNAPSHOT</version>
        </dependency>
```
