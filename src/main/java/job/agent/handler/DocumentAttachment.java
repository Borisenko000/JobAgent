package job.agent.handler;

/**
 * Файл-вложение для отправки в Telegram.
 * bytes и filename всегда существуют вместе — нельзя иметь одно без другого.
 */
public record DocumentAttachment(byte[] bytes, String filename) {}
