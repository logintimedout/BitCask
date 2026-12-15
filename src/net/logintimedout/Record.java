package net.logintimedout;

public class Record {
    private final String key;
    private final String value;
    private final long offset;
    private final boolean isActive;

    public Record(String key, String value, boolean isActive, long offset) {
        this.key = key;
        this.value = value;
        this.offset = offset;
        this.isActive = isActive;
    }

    public long getOffset() {
        return this.offset;
    }

    public String getKey() {
        return this.key;
    }

    public String getValue() {
        return this.value;
    }

    public boolean getIsActive() {
        return this.isActive;
    }


}