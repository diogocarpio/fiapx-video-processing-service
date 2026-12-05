# fiapx-video-processing-service

**Responsável:** Aluno 2.

Responsabilidades: consumir solicitações de processamento, extrair frames com FFmpeg, gerar ZIP e publicar eventos de sucesso/falha.

## Evento de entrada (rascunho)
`video.process.requested`:
```json
{
  "videoId": "UUID",
  "ownerId": "user-id",
  "inputObjectKey": "videos/...",
  "requestedAt": "2026-01-01T10:00:00Z"
}
```

## Próximas tarefas
1. Implementar download/upload no S3/MinIO.
2. Configurar exchange, binding, filas, retry, DLQ e política de ack.
3. Garantir idempotência para mensagens repetidas.
4. Publicar `video.processing.completed` ou `video.processing.failed`.
5. Limitar concorrência e recursos por worker; validar timeout e tamanho/duração do vídeo.
6. Testes unitários e de integração com FFmpeg/RabbitMQ.
