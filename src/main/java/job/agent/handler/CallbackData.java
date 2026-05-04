package job.agent.handler;

/**
 * Константы кодов inline-кнопок.
 *
 * Единственный источник правды для всех callback data.
 * MenuBuilder использует их при создании кнопок,
 * CallbackHandler — при обработке нажатий.
 * Изменить код кнопки нужно только здесь.
 */
public final class CallbackData {

    private CallbackData() {}

    public static final String TEMP          = "ctx:temp";
    public static final String PERM          = "ctx:perm";
    public static final String TRASH         = "ctx:trash";
    public static final String TRASH_CLEAR   = "ctx:trash_clear";
    public static final String TRASH_CONFIRM = "ctx:trash_confirm";
    public static final String TRASH_CANCEL  = "ctx:trash_cancel";
    public static final String EXPORT        = "ctx:export";
    public static final String CONTEXT       = "ctx:context";
}
