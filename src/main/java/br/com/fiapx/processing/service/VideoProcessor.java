package br.com.fiapx.processing.service;

import br.com.fiapx.processing.messaging.VideoProcessRequested;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class VideoProcessor {

    public void process(VideoProcessRequested event) {
        Path workDir = null;
        try {
            // TODO: baixar inputObjectKey do S3/MinIO para arquivo temporário.
            // Este placeholder local ajuda a estruturar o fluxo, mas não recebe o arquivo real ainda.
            workDir = Files.createTempDirectory("fiapx-" + event.videoId());
            Path input = workDir.resolve("input-video.mp4");
            Path frames = Files.createDirectory(workDir.resolve("frames"));
            Path outputZip = workDir.resolve("frames-" + event.videoId() + ".zip");

            if (!Files.exists(input)) {
                throw new IllegalStateException("Implementar download do vídeo do object storage: " + event.inputObjectKey());
            }

            extractFrames(input, frames);
            createZip(frames, outputZip);

            // TODO: enviar outputZip ao S3/MinIO.
            // TODO: publicar video.processing.completed para o serviço de API e notification.
        } catch (Exception exception) {
            // TODO: publicar video.processing.failed com código/mensagem segura.
            throw new RuntimeException("Falha ao processar vídeo " + event.videoId(), exception);
        } finally {
            if (workDir != null) deleteRecursively(workDir);
        }
    }

    void extractFrames(Path input, Path framesDirectory) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(
                "ffmpeg", "-i", input.toString(), "-vf", "fps=1",
                "-y", framesDirectory.resolve("frame_%04d.png").toString()
        ).redirectErrorStream(true).start();

        boolean finished = process.waitFor(30, TimeUnit.MINUTES);
        if (!finished) {
            process.destroyForcibly();
            throw new IllegalStateException("Tempo limite excedido no FFmpeg");
        }
        if (process.exitValue() != 0) throw new IllegalStateException("FFmpeg retornou código " + process.exitValue());
    }

    void createZip(Path sourceDirectory, Path zipPath) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(zipPath));
             var files = Files.list(sourceDirectory)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                zip.putNextEntry(new ZipEntry(file.getFileName().toString()));
                Files.copy(file, zip);
                zip.closeEntry();
            }
        }
    }

    private void deleteRecursively(Path path) {
        try (var paths = Files.walk(path)) {
            paths.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ignored) {}
            });
        } catch (IOException ignored) {}
    }
}
