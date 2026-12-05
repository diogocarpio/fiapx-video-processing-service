package br.com.fiapx.processing.messaging;

import br.com.fiapx.processing.service.VideoProcessor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class VideoProcessingListener {
    private final VideoProcessor processor;

    public VideoProcessingListener(VideoProcessor processor) {
        this.processor = processor;
    }

    @RabbitListener(queues = "${app.messaging.video-queue:video.process.requested}")
    public void onMessage(VideoProcessRequested event) {
        // TODO: configurar retry, DLQ, ack manual conforme estratégia e idempotência por videoId.
        processor.process(event);
    }
}
