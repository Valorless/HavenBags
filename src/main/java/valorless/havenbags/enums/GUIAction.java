package valorless.havenbags.enums;

public enum GUIAction {
    NULL, NONE, PREV_PAGE, NEXT_PAGE, CONFIRM, CANCEL, RETURN, CREATE, RESTORE, PREVIEW, DELETE, PAGE_INDICATOR;

    public static GUIAction get(String action) {
        if(action == null) return NULL;
        try {
            return GUIAction.valueOf(action.toUpperCase());
        } catch (IllegalArgumentException e) {
            return NULL;
        }
    }
}