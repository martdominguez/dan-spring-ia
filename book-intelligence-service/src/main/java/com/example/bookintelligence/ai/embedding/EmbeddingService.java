package com.example.bookintelligence.ai.embedding;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {
    private static final int FALLBACK_DIMENSIONS = 128;
    private final ObjectProvider<EmbeddingModel> embeddingModel;

    public EmbeddingService(ObjectProvider<EmbeddingModel> embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public float[] embed(String text) {
        EmbeddingModel model = embeddingModel.getIfAvailable();
        if (model != null) {
            try {
                return model.embed(text == null ? "" : text);
            } catch (RuntimeException ignored) {
                // Teaching fallback: semantic endpoints remain usable without a running model.
            }
        }
        return hashedEmbedding(text == null ? "" : text);
    }

    public double cosine(float[] left, float[] right) {
        double dot = 0;
        double leftNorm = 0;
        double rightNorm = 0;
        int length = Math.min(left.length, right.length);
        for (int i = 0; i < length; i++) {
            dot += left[i] * right[i];
            leftNorm += left[i] * left[i];
            rightNorm += right[i] * right[i];
        }
        if (leftNorm == 0 || rightNorm == 0) {
            return 0;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    private static float[] hashedEmbedding(String text) {
        float[] vector = new float[FALLBACK_DIMENSIONS];
        Arrays.stream(text.toLowerCase().split("\\W+"))
                .filter(token -> !token.isBlank())
                .forEach(token -> vector[index(token)] += 1.0f);
        return vector;
    }

    private static int index(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return Byte.toUnsignedInt(digest[0]) % FALLBACK_DIMENSIONS;
        } catch (Exception ex) {
            return Math.abs(token.hashCode()) % FALLBACK_DIMENSIONS;
        }
    }
}
