package net.logintimedout;

public class Record {
    private String key;
    private String value;
    private long offset;
    private boolean isActive;

    public Record(String key, String value) {
        this.key = key;
        this.value = value;
        this.isActive = true;
        this.offset = 0;
    }

    public Record(String key, String value, boolean isActive, long offset) {
        this.key = key;
        this.value = value;
        this.offset = offset;
        this.isActive = isActive;
    }

    public long getOffset() {
        return this.offset;
    }

    public void setOffset(long offset) {
        this.offset = offset;
    }

    public String getKey() {
        return this.key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean getIsActive() {
        return this.isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }

    // compares two Record objects by key and value
    public boolean isSameRecord(Record other) {
        if (other == null) {
            return false;
        }
        return this.key.equals(other.key) && this.value.equals(other.value);
    }

    @Override
    public String toString() {
        return "Record{key='" + key + "', value='" + value + "', isActive=" + isActive + ", offset=" + offset + "}";
    }
}