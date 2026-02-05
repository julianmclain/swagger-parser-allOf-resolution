package org.example;

import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import io.swagger.v3.core.util.Json;

public class Main {
    public static void main(String[] args) {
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
