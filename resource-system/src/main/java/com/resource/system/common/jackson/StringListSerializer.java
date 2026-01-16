package com.resource.system.common.jackson;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.util.List;

public class StringListSerializer extends JsonSerializer<List<String>> {

    @Override
    public void serialize(List<String> list, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeStartArray();
        for (String item : list) {
            gen.writeString(item);
        }
        gen.writeEndArray();
    }
}
