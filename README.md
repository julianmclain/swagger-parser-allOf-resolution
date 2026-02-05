# swagger-parser allOf $ref Resolution Bug

## The Bug

With `resolveFully(true)`, parsing the following schema does not resolve the `$ref`:

```json
"Contact": {
  "allOf": [
    { "$ref": "#/components/schemas/SObject" },
    { "type": "object", "properties": { "FirstName": { "type": "string" } } }
  ]
}
```

## Reproduction

```java
public class Main {
    static void main(String[] args) {
        // excerpt from the Salesforce OpenAPI spec
        String spec = """
            {
              "openapi": "3.0.3",
              "info": { "title": "Test", "version": "1.0" },
              "paths": {},
              "components": {
                "schemas": {
                  "SObject": {
                    "type": "object",
                    "properties": {
                      "attributes": { "type": "object" }
                    }
                  },
                  "Contact": {
                    "allOf": [
                      { "$ref": "#/components/schemas/SObject" },
                      {
                        "type": "object",
                        "properties": {
                          "FirstName": { "type": "string" }
                        }
                      }
                    ]
                  }
                }
              }
            }
            """;

        ParseOptions options = new ParseOptions();
        options.setResolve(true);
        options.setResolveFully(true);

        SwaggerParseResult result = new OpenAPIV3Parser().readContents(spec, null, options);
        Schema<?> contact = result.getOpenAPI().getComponents().getSchemas().get("Contact");

        System.out.println(Json.pretty(contact.getAllOf()));
    }
}
```

Expected:
```json
[ {
  "type" : "object",
  "properties" : {
    "attributes" : {
      "type" : "object"
    }
  }
}, {
  "type" : "object",
  "properties" : {
    "FirstName" : {
      "type" : "string"
    }
  }
} ]
```

Actual:
```json

[ {
  "$ref" : "#/components/schemas/SObject"
}, {
  "type" : "object",
  "properties" : {
    "FirstName" : {
      "type" : "string"
    }
  }
} ]
```

## Run

```bash
./gradlew run
```
