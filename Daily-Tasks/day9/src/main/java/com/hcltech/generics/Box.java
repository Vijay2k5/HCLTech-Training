package com.hcltech.generics;

public class Box<T extends Number> {
    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }

    public double doubleValue() {
        return value != null ? value.doubleValue() : 0.0;
    }

    @Override
    public String toString() {
        return "Box[" + value + "]";
    }
}