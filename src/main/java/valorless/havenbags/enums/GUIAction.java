package valorless.havenbags.enums;

/**
 * Logical actions handled by paged and interactive GUIs.
 */
public enum GUIAction {
    /** Represents an invalid or unknown action value. */
    NULL,
    /** No action should be applied. */
    NONE,
    /** Navigate to the previous page. */
    PREV_PAGE,
    /** Navigate to the next page. */
    NEXT_PAGE,
    /** Confirm the current action. */
    CONFIRM,
    /** Cancel the current action. */
    CANCEL,
    /** Return to the previous GUI context. */
    RETURN,
    /** Create a new object/action target. */
    CREATE,
    /** Restore a previously deleted object/action target. */
    RESTORE,
    /** Preview object/action output. */
    PREVIEW,
    /** Delete the selected object/action target. */
    DELETE,
    /** Non-interactive page indicator item. */
    PAGE_INDICATOR;

    /**
     * Resolves a GUI action from text.
     *
     * @param action action name
     * @return parsed action, or {@link #NULL} if invalid
     */
    public static GUIAction get(String action) {
        if(action == null) return NULL;
        try {
            return GUIAction.valueOf(action.toUpperCase());
        } catch (IllegalArgumentException e) {
            return NULL;
        }
    }
}