package br.com.fiapx.processing.messaging;

import java.time.Instant;
import java.util.UUID;

public record VideoProcessRequested(
        UUID videoId,
        String ownerId,
        String inputObjectKey,
        Instant requestedAt
) {}
