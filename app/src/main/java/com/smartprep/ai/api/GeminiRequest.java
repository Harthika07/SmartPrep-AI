package com.smartprep.ai.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GeminiRequest {
    private List<GeminiContent> contents;

    public GeminiRequest(List<GeminiContent> contents) {
        this.contents = contents;
    }

    public static class GeminiContent {
        private List<GeminiPart> parts;

        public GeminiContent(List<GeminiPart> parts) {
            this.parts = parts;
        }
    }

    public static class GeminiPart {
        private String text;

        public GeminiPart(String text) {
            this.text = text;
        }
    }
}
