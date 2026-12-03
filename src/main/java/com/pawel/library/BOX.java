package com.pawel.library;

public class BOX<l> {

    private l value;

    public void setValue(l value) {
        this.value = value;
    }

    public l getValue() {
        return value;
    }
}